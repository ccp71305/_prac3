package com.inttra.mercury.menus.resources;

import com.codahale.metrics.annotation.Timed;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.google.common.base.Joiner;
import com.google.common.base.Strings;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.config.ConsumerServiceConfig;
import com.inttra.mercury.auth.config.EnvironmentConfig;
import com.inttra.mercury.auth.config.ExternalMenuLinkConfig;
import com.inttra.mercury.auth.config.SamlConfig;
import com.inttra.mercury.auth.config.assertion.AssertionAttributeKey;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.menus.model.Menu;
import com.inttra.mercury.menus.model.MenuConfig;
import com.inttra.mercury.menus.service.I18nService;
import com.inttra.mercury.menus.service.CountryConfigurationService;
import com.inttra.mercury.storedconfiguration.model.UIConfigurationEntry;
import com.inttra.mercury.storedconfiguration.service.UIConfigurationService;
import com.inttra.mercury.users.model.UserCompany;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.utils.misc.AuthHelper;
import com.inttra.mercury.utils.misc.Constants;
import com.inttra.mercury.utils.templateengine.TemplateEngine;
import freemarker.template.TemplateException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.CookieParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Singleton
@Path("/menus")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class MenuResource {
    private final String SERVICE_NAME_INTRANSIT_VISIBILITY = "intransitvisibility";
    private final String SERVICE_NAME_BLUME_VISIBILITY = "blume";
    private final String UI_CONFIGURATION_CACHE_KEY = "UI_CONFIGURATION_CACHE";

    private List<Menu> moduleItemsResponse;
    private final String COMMON_MODULE_ENTITLEMENTS = " Administration Profile Shipment Shop";

    private EnvironmentConfig environmentConfig;

    private TemplateEngine templateEngine;

    private UserService userService;

    private I18nService i18nService;
    private CountryConfigurationService countryConfigurationService;

    private Cache<String, List<Menu>> menuCache;
    private Cache<String, List<Menu>> headerCache;

    private Cache<String, List<UIConfigurationEntry>> uiConfigurationCache;

    private SamlConfig samlConfig;
    private List<ExternalMenuLinkConfig> externalMenuLinks;

    private UIConfigurationService uiConfigurationService;

    @Inject
    public MenuResource(AuthServiceConfig authServiceConfig,
                        TemplateEngine templateEngine,
                        UserService userService,
                        I18nService i18nService,
                        UIConfigurationService uiConfigurationService,
                        CountryConfigurationService countryConfigurationService) {
        this.templateEngine = templateEngine;
        this.uiConfigurationService = uiConfigurationService;
        this.countryConfigurationService = countryConfigurationService;


        try {
            this.environmentConfig = authServiceConfig.getEnvironmentConfig();
            this.userService = userService;
            this.i18nService = i18nService;
            this.countryConfigurationService = countryConfigurationService;
            this.samlConfig = authServiceConfig.getSamlConfig();
            this.externalMenuLinks = authServiceConfig.getExternalMenuLinks();
                log.debug("Loaded {} external menu link entries from configuration",
                    externalMenuLinks == null ? 0 : externalMenuLinks.size());

            ObjectMapper objectMapper = new ObjectMapper();
            String moduleItemsResponseString = templateEngine.prepareModuleItemsResponseTemplate(environmentConfig);
            moduleItemsResponse = objectMapper.readValue(moduleItemsResponseString, new TypeReference<List<Menu>>(){});

            menuCache = CacheBuilder.newBuilder().expireAfterWrite(5, TimeUnit.MINUTES).build();
            headerCache = CacheBuilder.newBuilder().expireAfterWrite(5, TimeUnit.MINUTES).build();
            uiConfigurationCache = CacheBuilder.newBuilder().expireAfterWrite(30, TimeUnit.MINUTES).build();

        } catch (IOException | TemplateException e) {
            e.printStackTrace();
        }
    }

    @GET
    @Timed
    @Path("/menu-items")
    public List<Menu> getMenuItems(@Context SecurityContext securityContext,
                                   @CookieParam("INTTRA_LANGUAGE_ID") String legacyLang,
                                   @CookieParam("locale_pref") String newLang) {
        User loggedInUser = (User) securityContext.getUserPrincipal();

        String lang = deriveLanguage(legacyLang, newLang);
        String cacheKey = buildCacheKey(loggedInUser, lang);

        List<Menu> menu = menuCache.getIfPresent(cacheKey);
        if(menu == null) {
            menu = getMenus(loggedInUser, i18nService.getBundles(lang));
            menuCache.put(cacheKey, menu);
        }
        return prepMenu(menu, uiConfigurationService.getDomainSwitchFlag());
    }

    private List<Menu> getMenus(User loggedInUser, Map<String, String> langBundle) {
        try {
            boolean enableIntransitVisibility = userService.isGLVEnabled(loggedInUser);
            boolean showBlumeVisibilityLink = hasBlumeVisibilityAccess(loggedInUser);
            /**
             * Intransit Visibility link in stored in saml configuration.
             */
            String intransitVisibilityLink = enableIntransitVisibility ?
                            getServiceUrlByServiceName(SERVICE_NAME_INTRANSIT_VISIBILITY)
                    : null;
            String blumeVisibilityLink = showBlumeVisibilityLink ? getServiceUrlByServiceName(SERVICE_NAME_BLUME_VISIBILITY) : null;
            // Determine if company has WT Enterprise Code
            boolean ratesLinkEnabled = hasWTEnterpriseCode(loggedInUser) && !Strings.isNullOrEmpty(environmentConfig.getRatesUrl());
            String menuItemsResponseString = templateEngine.prepareMenuItemsResponseTemplate(MenuConfig.builder()
                    .environmentConfig(environmentConfig)
                    .roles(Joiner.on(" ").join(loggedInUser.getAllRoles()))
                    .migratedModules(Joiner.on(" ").join(userService.getMigratedModulesForCompany(loggedInUser.getCompanyId())))
                    .entitlements(Joiner.on(" ").join(loggedInUser.getEntitlements()) + COMMON_MODULE_ENTITLEMENTS)
                    .companyFunction(Joiner.on(" ").join(userService.getUserCompanyFunctions(loggedInUser.getCompanyId())))
                    .langBundle(langBundle)
                    .showPaycargoPaymentLink(isPayCargoLinkEnabled(loggedInUser))
                    .showIntransitvisibilityLink(enableIntransitVisibility)
                    .intransitvisibilityLink(intransitVisibilityLink)
                    .showBlumeVisibilityLink(showBlumeVisibilityLink)
                    .blumeVisibilityLink(blumeVisibilityLink)
                    .inttraCompanyId(String.valueOf(loggedInUser.getCompanyId()))
                    .uiConfigurationFlags(getUIConfigurationFlags(loggedInUser))
                    .ratesLinkEnabled(ratesLinkEnabled)
                    .build());

            return new ObjectMapper(new YAMLFactory()).readValue(menuItemsResponseString, new TypeReference<List<Menu>>(){});
        } catch (IOException | TemplateException e) {
            log.error("Menu template Processing Failure", e);
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    private Map<String, Boolean> getUIConfigurationFlags(User loggedInUser) {
        List<UIConfigurationEntry> uiConfigurationEntries = new ArrayList<>();
        try {
            uiConfigurationEntries.addAll(uiConfigurationCache.get(UI_CONFIGURATION_CACHE_KEY, new Callable<List<UIConfigurationEntry>>() {
                @Override
                public List<UIConfigurationEntry> call() throws Exception {
                    return uiConfigurationService.fetchAllUIConfigurations();
                }
            }));
        } catch (ExecutionException e) {
            log.error("Error while generating UI configuration", e);
        }

        Optional<UIConfigurationEntry> premiumVisibilityConfig = uiConfigurationService.getPremiumVisibilityFlag(loggedInUser);
        if(premiumVisibilityConfig.isPresent()) {
            uiConfigurationEntries.add(premiumVisibilityConfig.get());
        }

        return uiConfigurationEntries.stream().filter(Objects::nonNull)
                .filter(config -> "true".equalsIgnoreCase(config.getValue()) || "false".equalsIgnoreCase(config.getValue()))
                .collect(Collectors.toMap(config -> config.getName(), config -> Boolean.parseBoolean(config.getValue())));
    }

    /**
     * Returns true if the user's company has a WT Enterprise Code assigned.
     */
    private boolean hasWTEnterpriseCode(User loggedInUser) {
        try {
            userService.updatedUserWithAdditionalInfo(loggedInUser);
            Object code = AssertionAttributeKey.WT_ENTERPRISE_CODE.extractValue(loggedInUser);
            return code != null && !Strings.isNullOrEmpty(code.toString());
        } catch (Exception e) {
            log.warn("Failed to check WT Enterprise Code for user {}: {}", loggedInUser.getId(), e.getMessage());
            return false;
        }
    }

    /**
     * Determines if the Blume menu link should be shown for the logged-in user.
     * <p>
     * Rule: user must have ContainerEvent entitlement and at least one of
     * BlumeVisibilityDashboard or BlumeDnD submodule entitlements.
     */
    private boolean hasBlumeVisibilityAccess(User loggedInUser) {
        try {
            // Hard gate on module entitlement before running submodule lookup.
            boolean hasContainerEventEntitlement = Optional.ofNullable(loggedInUser.getEntitlements())
                    .orElse(Collections.emptySet())
                    .stream()
                    .filter(Objects::nonNull)
                    .anyMatch(entitlement -> Constants.CONTAINER_EVENT_MODULE.equalsIgnoreCase(entitlement));

            if (!hasContainerEventEntitlement || loggedInUser.getNetworkParticipantId() == null) {
                log.debug("Blume link disabled for userId={} due to missing ContainerEvent entitlement or networkParticipantId",
                        loggedInUser.getId());
                return false;
            }

            List<String> containerEventSubmodules = Optional.ofNullable(userService.getSubmodulesForNetworkParticipant(
                            loggedInUser.getNetworkParticipantId(),
                            Constants.CONTAINER_EVENT_MODULE))
                    .orElse(Collections.emptyList());

            boolean hasBlumeSubmodule = containerEventSubmodules.stream()
                    .filter(Objects::nonNull)
                    .map(String::trim)
                    .anyMatch(submodule -> Constants.BLUME_VISIBILITY_DASHBOARD_SUBMODULE.equalsIgnoreCase(submodule)
                            || Constants.BLUME_DND_SUBMODULE.equalsIgnoreCase(submodule));

            log.debug("Blume link access for userId={} evaluated to {} using {} ContainerEvent submodules",
                    loggedInUser.getId(), hasBlumeSubmodule, containerEventSubmodules.size());

            return hasBlumeSubmodule;
        } catch (Exception e) {
            log.warn("Failed to evaluate Blume visibility access for user {}: {}", loggedInUser.getId(), e.getMessage());
            return false;
        }
    }

    /**
     * Resolves menu link URL by service name.
     * <p>
     * Primary source is externalMenuLinks. Falls back to SAML consumerServiceConfigs
     * for backward compatibility while configurations are migrated.
     */
    private String getServiceUrlByServiceName(String serviceName) {
        if (externalMenuLinks != null && !externalMenuLinks.isEmpty()) {
            Optional<String> externalServiceUrl = externalMenuLinks.stream()
                    .filter(Objects::nonNull)
                    .filter(link -> serviceName.equalsIgnoreCase(link.getServiceName()))
                    .map(ExternalMenuLinkConfig::getServiceUrl)
                    .findFirst();

            if (externalServiceUrl.isPresent()) {
                log.debug("Resolved serviceName={} URL from externalMenuLinks config", serviceName);
                return externalServiceUrl.get();
            }

            log.debug("serviceName={} not found in externalMenuLinks, checking SAML consumerServiceConfigs fallback", serviceName);
        }

        if (samlConfig == null || samlConfig.getConsumerServiceConfigs() == null) {
            log.debug("No URL mapping found for serviceName={} because both externalMenuLinks and SAML consumerServiceConfigs are unavailable", serviceName);
            return null;
        }

        Optional<String> samlServiceUrl = samlConfig.getConsumerServiceConfigs().stream()
                .filter(csConfig -> serviceName.equalsIgnoreCase(csConfig.getServiceName()))
                .map(ConsumerServiceConfig::getServiceUrl)
                .findFirst()
                ;

        if (samlServiceUrl.isPresent()) {
            log.debug("Resolved serviceName={} URL from SAML consumerServiceConfigs fallback", serviceName);
            return samlServiceUrl.get();
        }

        log.debug("No URL mapping found for serviceName={} in externalMenuLinks or SAML fallback", serviceName);
        return null;
    }

    private boolean isPayCargoLinkEnabled(User loggedInUser){
        List<String> countryNames = countryConfigurationService.getCountryConfig(environmentConfig.getPaycargoNetworkParticipantId());
        return loggedInUser.getAddress() != null &&
                loggedInUser.getAddress().getCountry() != null &&
                countryNames.stream().anyMatch(loggedInUser.getAddress().getCountry()::equalsIgnoreCase);
    }

    @GET
    @Timed
    @Path("/header-items")
    public List<Menu> getHeaderItems(@Context SecurityContext securityContext,
                                     @CookieParam("INTTRA_LANGUAGE_ID") String legacyLang,
                                     @CookieParam("locale_pref") String newLang) {
        User loggedInUser = (User) securityContext.getUserPrincipal();
        String lang = deriveLanguage(legacyLang, newLang);
        String cacheKey = buildCacheKey(loggedInUser, lang);

        List<Menu> header = headerCache.getIfPresent(cacheKey);
        if(header == null) {
            header = getHeaders(loggedInUser, i18nService.getBundles(lang));
            headerCache.put(cacheKey, header);
        }
        return prepMenu(header, uiConfigurationService.getDomainSwitchFlag());
    }

    private List<Menu> getHeaders(User loggedInUser, Map<String, String> langBundle) {
        List<UserCompany> userCompanies = userService.getUserCompanies(loggedInUser.getUserId());

        String displayName = loggedInUser.getFirstName() + " " + loggedInUser.getSurName();
        Boolean showSwitchCompanyLink = false;
        Boolean switchedContext = false;

        if (userCompanies != null && userCompanies.size() > 1 && (!loggedInUser.isLegacyUser())) {
            UserCompany userPrimaryCompany = userCompanies.stream().filter(userCompany -> userCompany.getPreferred()).findFirst().get();
            if (!loggedInUser.getCompanyId().equals(userPrimaryCompany.getInttraCompanyId())) {
                displayName = displayName + " (" + loggedInUser.getCompanyName() + ", " + loggedInUser.getAddress().getCity() + ", " + loggedInUser.getAddress().getCountry() + ")";
                switchedContext = true;
            }
             showSwitchCompanyLink = true;
        }

        // Handle special characters such as :, – or ? which would cause YAML file creation to fail
        displayName = "\"" + displayName.replaceAll("\"","\\\\\"") + "\"";
        MenuConfig menuConfig = MenuConfig.builder()
                .companyName("\"" +loggedInUser.getCompanyName().replaceAll("\"","\\\\\"")+ "\"")
                .inttraCompanyId(String.valueOf(loggedInUser.getCompanyId()))
                .userName(displayName)
                .environmentConfig(environmentConfig)
                .roles(Joiner.on(" ").join(loggedInUser.getAllRoles()))
                .companyFunction(Joiner.on(" ").join(userService.getUserCompanyFunctions(loggedInUser.getCompanyId())))
                .langBundle(langBundle)
                .showSwitchCompanyLink(showSwitchCompanyLink)
                .switchedContext(switchedContext)
                .carrierConnectionsV2Enabled(uiConfigurationService.getCarrierConnectionsV2Config())
                .showMyAccountLink(!uiConfigurationService.getE2ProxyEnabled())
                .build();

        if (loggedInUser.getAddress() != null) {
            menuConfig.setCompanyLocation(loggedInUser.getAddress().getCity() + " " + loggedInUser.getAddress().getCountry());
        }

        try {
            String headerItemsResponseString = templateEngine.prepareheaderItemsResponseTemplate(menuConfig);
            return new ObjectMapper(new YAMLFactory()).readValue(headerItemsResponseString, new TypeReference<List<Menu>>(){});
        } catch (IOException | TemplateException e) {
            log.error("Header template Processing Failure", e);
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    @GET
    @Timed
    @Path("/module-items")
    public List<Menu> getModuleItems(@Context SecurityContext securityContext) {
        User loggedInUser = (User) securityContext.getUserPrincipal();
        String entitlements = Joiner.on(" ").join(loggedInUser.getEntitlements()) + COMMON_MODULE_ENTITLEMENTS;

        List<Menu> moduleItems = new ArrayList<>();
        moduleItemsResponse.forEach(menu -> {
           if (entitlements.contains(menu.getItemName())) {
               moduleItems.add(menu);
           }
        });
        return moduleItems;
    }

    private String buildCacheKey(User loggedInUser, String lang) {
        return "P" + loggedInUser.getId() + "C" + loggedInUser.getCompanyId() + "L" + lang;
    }

    private String deriveLanguage(@CookieParam("INTTRA_LANGUAGE_ID") String legacyLang, @CookieParam("locale_pref") String newLang) {
        String lang = "en";
        if (Strings.isNullOrEmpty(newLang)) {
            if (!Strings.isNullOrEmpty(legacyLang)) {
                lang = i18nService.toStandardLang(legacyLang);
            }
        } else {
            lang = i18nService.toStandardLang(newLang);
        }
        return lang;
    }

    private List<Menu> prepMenu(List<Menu> menuList, boolean domainSwitch) {
        if(menuList != null && !menuList.isEmpty()) {
            return menuList.stream().map(mnu -> updateMenuItemUrl(mnu, domainSwitch)).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    private Menu updateMenuItemUrl(Menu menu, boolean domainSwitch) {
        Objects.requireNonNull(menu);
        menu.setItemLinkUrl(AuthHelper.prepUrlForDomainSwitch(menu.getItemLinkUrl(), domainSwitch));
        if(menu.getChildItems() != null && !menu.getChildItems().isEmpty()) {
            menu.setChildItems(prepMenu(menu.getChildItems(), domainSwitch));
        }
        return menu;
    }
}
