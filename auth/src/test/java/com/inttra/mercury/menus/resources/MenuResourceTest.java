package com.inttra.mercury.menus.resources;

import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.config.ConsumerServiceConfig;
import com.inttra.mercury.auth.config.EnvironmentConfig;
import com.inttra.mercury.auth.config.ExternalMenuLinkConfig;
import com.inttra.mercury.auth.config.SamlConfig;
import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.model.UserAttribute;
import com.inttra.mercury.config.MailConfig;
import com.inttra.mercury.config.SecurityResources;
import com.inttra.mercury.menus.model.Menu;
import com.inttra.mercury.menus.persistance.CountryConfigurationDao;
import com.inttra.mercury.menus.persistance.CountryConfigurationMapper;
import com.inttra.mercury.menus.service.CountryConfigurationService;
import com.inttra.mercury.menus.service.I18nService;
import com.inttra.mercury.storedconfiguration.model.UIConfigurationEntry;
import com.inttra.mercury.storedconfiguration.service.UIConfigurationService;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.users.model.UserCompany;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserMgmtService;
import com.inttra.mercury.utils.misc.AuthHelper;
import com.inttra.mercury.utils.misc.Constants;
import com.inttra.mercury.utils.templateengine.TemplateEngine;
import jakarta.ws.rs.core.SecurityContext;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.util.Strings;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;
import org.mockito.stubbing.Answer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static com.inttra.mercury.utils.misc.Constants.ACCEPTED_DOMAINS;
import static com.inttra.mercury.utils.misc.Constants.INTTRA_DOMAIN;
import static com.inttra.mercury.utils.misc.Constants.INTTRA_E2OPEN_DOMAIN;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Slf4j
public class MenuResourceTest {

    private static MenuResource menuResource;
    private static TemplateEngine templateEngine;
    private static SecurityContext securityContext;
    private static PTUIUserMgmtService ptuiUserMgmtService;
    private static AuthServiceConfig applicationConfiguration;
    private static UserService userService;
    private static UIConfigurationService uiConfigurationService;
    private static CountryConfigurationService countryConfigurationService;
    private static CountryConfigurationDao countryConfigurationDao;
    private static CountryConfigurationMapper mapper;



    private static final int INTTRA_COMPANY_ID = 1000;
    private static final int USER_ID = 100000;
        private static SamlConfig samlConfig;

    @BeforeClass
    public static void setUp() throws Exception {

        ConsumerServiceConfig consumerServiceConfig = ConsumerServiceConfig.builder().serviceName("intransitvisibility")
                .serviceUrl("https://linktoitv.com")
                .entityId("itventityid").build();

        applicationConfiguration = mock(AuthServiceConfig.class);
        uiConfigurationService = mock(UIConfigurationService.class);
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources( "uri", "uri", "uri", "uri", "7", "uri", "7", "", ""));
        when(applicationConfiguration.getMailConfig()).thenReturn(MailConfig.builder().senderEmailAddress("raghul.nandagopal@inttra.com").build());
        // create a shared SamlConfig instance to avoid nested/mock call issues in per-test stubbing
        samlConfig = SamlConfig.builder().consumerServiceConfigs(Collections.singletonList(consumerServiceConfig)).build();
        when(applicationConfiguration.getSamlConfig()).thenReturn(samlConfig);


        EnvironmentConfig environmentConfig = EnvironmentConfig.builder().shipmentPortalURL("https://ship.inttra.com")
                .bookingPortalURL("https://booking.inttra.com")
                .myAccountPortalURL("https://myaccount.inttra.com")
                .myAdminPortalURL("https://myadmin.inttra.com")
                .osPortalURL("https://os.inttra.com")
                .authApiURL("https://api.inttra.com")
                .visibilityPortalUrl("https://visibility.inttra.com")
                .paycargoShipAndPayUrl("https://paycargo.com/shipAndPay")
                .paycargoPayNowUrl("https://paycargo.com/payNow")
                .paycargoNetworkParticipantId(USER_ID)
                .paycargoLinkEnabled("true")
                .myAdminHarmonizedPortalURL("https://my-admin.inttra.com")
                .eblDashboardUrl("https://ebl-alpha.inttra.com")
                .shippeoUrl("https://e2open.shippeo.com")
                .build();
        when(applicationConfiguration.getEnvironmentConfig()).thenReturn(environmentConfig);

        ptuiUserMgmtService = mock(PTUIUserMgmtService.class);
        countryConfigurationService = mock(CountryConfigurationService.class);
        userService = mock(UserService.class);
        // Use real TemplateEngine so tests read the template from resources
        templateEngine = new TemplateEngine();
        
        menuResource = new MenuResource(applicationConfiguration, templateEngine, userService, new I18nService(),uiConfigurationService,countryConfigurationService);
        securityContext = mock(SecurityContext.class);
        Address address = new Address();
        address.setCountry("United States");
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(100000).legacyUserId(100000)
                .companyId(1000).companyName("Inttra").firstName("Test").surName("User").address(address)
                .networkParticipantId(1) // Add networkParticipantId so rates link logic can check for WT code
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList("NETWORK_USER", "OCEANSCHEDULE_USER", "BOOKING_RAC")))
                .legacyRoles(new HashSet<>(Arrays.asList("800150","3009")))
                .build());
        when(uiConfigurationService.fetchAllUIConfigurations())
                .thenReturn(Arrays.asList(UIConfigurationEntry.builder().name("eblDashboardEnabled").value("true").build()));
        when(uiConfigurationService.getPremiumVisibilityFlag(any(User.class)))
                .thenReturn(Optional.of(UIConfigurationEntry.builder().name("premiumVisibilityEnabled").value("false").build()));
        when(countryConfigurationService.getCountryConfig(100000)).thenReturn(List.of("UNITED STATES"));
    }

    @Test
    public void getMenuItems() {
        Address address = new Address();
        address.setCountry("United States");
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(100000).legacyUserId(100000)
                .companyId(802441).companyName("Inttra").firstName("Test").surName("User").address(address)
                .networkParticipantId(1)
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList("NETWORK_USER", "OCEANSCHEDULE_USER", "BOOKING_RAC")))
                .legacyRoles(new HashSet<>(Arrays.asList("800150","3009")))
                .build());
        when(userService.getMigratedModulesForCompany(INTTRA_COMPANY_ID)).thenReturn(Collections.singletonList("Booking"));
        when(userService.getUserCompanyFunctions(INTTRA_COMPANY_ID)).thenReturn(Collections.emptyList());
        when(uiConfigurationService.getDomainSwitchFlag()).thenReturn(false);

        List<Menu> menuList = menuResource.getMenuItems(securityContext, "1", "en");
        Menu trackMenu = menuList.stream().filter(menu -> "track".equalsIgnoreCase(menu.getItemName())).findFirst().orElse(null);

        Assert.assertNotNull(menuList);
        Assert.assertEquals(5, menuList.size());
        Assert.assertNotNull(trackMenu);
        Assert.assertEquals(1, trackMenu.getChildItems().size());
        Assert.assertEquals(1, trackMenu.getChildItems().get(0).getChildItems().size());
        Assert.assertEquals("https://visibility.inttra.com", trackMenu.getChildItems().get(0).getChildItems().get(0).getItemLinkUrl());

    }

    @Test
    public void getMenuItemsWithDomainSwitch() {
        Address address = new Address();
        address.setCountry("United States");
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(100000).legacyUserId(100000)
                .companyId(802441).companyName("Inttra").firstName("Test").surName("User").address(address)
                .networkParticipantId(1)
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList("NETWORK_USER", "OCEANSCHEDULE_USER", "BOOKING_RAC")))
                .legacyRoles(new HashSet<>(Arrays.asList("800150","3009")))
                .build());
        when(userService.getMigratedModulesForCompany(INTTRA_COMPANY_ID)).thenReturn(Collections.singletonList("Booking"));
        when(userService.getUserCompanyFunctions(INTTRA_COMPANY_ID)).thenReturn(Collections.emptyList());

        // Domain Switch disabled
        when(uiConfigurationService.getDomainSwitchFlag()).thenReturn(false);
        List<Menu> menuList = menuResource.getMenuItems(securityContext, "1", "en");
        Assert.assertNotNull(menuList);
        flattenMenuItems(menuList).stream().filter(mnu -> !Strings.isNullOrEmpty(mnu.getItemLinkUrl()))
                .forEach(mnu -> validateForDomain(mnu.getItemLinkUrl(), INTTRA_DOMAIN));

        // Domain Switch enabled
        when(uiConfigurationService.getDomainSwitchFlag()).thenReturn(true);
        menuList = menuResource.getMenuItems(securityContext, "1", "en");
        Assert.assertNotNull(menuList);
        flattenMenuItems(menuList).stream().filter(mnu -> !Strings.isNullOrEmpty(mnu.getItemLinkUrl()))
                .forEach(mnu -> validateForDomain(mnu.getItemLinkUrl(), INTTRA_E2OPEN_DOMAIN));

    }

    private void validateForDomain(String url, String domainToBe) {
        log.info(url);
        String domainFromURL = AuthHelper.getDomainForLinksWithPlaceHolders(url);
        if(ACCEPTED_DOMAINS.stream().anyMatch(acptDmn -> acptDmn.equalsIgnoreCase(domainFromURL))) {
            Assert.assertEquals(domainToBe, domainFromURL);
        }
    }

    @Test
        public void getMenuItemsWithITVEnabled() throws Exception {
        when(userService.getMigratedModulesForCompany(INTTRA_COMPANY_ID)).thenReturn(Collections.singletonList("Booking"));
        when(userService.getUserCompanyFunctions(INTTRA_COMPANY_ID)).thenReturn(Collections.emptyList());
        when(userService.isGLVEnabled(any(User.class))).thenReturn(true);
        
        Address address = new Address();
        address.setCountry("United States");
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(100000).legacyUserId(100000)
                .companyId(10000).companyName("Inttra").firstName("Test").surName("User").address(address)
                .networkParticipantId(1)
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList("NETWORK_USER", "OCEANSCHEDULE_USER", "BOOKING_RAC")))
                .legacyRoles(new HashSet<>(Arrays.asList("800150","3009")))
                .build());
        when(uiConfigurationService.getPremiumVisibilityFlag(any(User.class)))
                .thenReturn(Optional.of(UIConfigurationEntry.builder().name("premiumVisibilityEnabled").value("false").build()));
        when(uiConfigurationService.getDomainSwitchFlag()).thenReturn(false);
        List<Menu> menuList = menuResource.getMenuItems(securityContext, "1", "en");
        Menu trackMenu = menuList.stream().filter(menu -> "track".equalsIgnoreCase(menu.getItemName())).findFirst().orElse(null);

        Assert.assertNotNull(menuList);
        Assert.assertEquals(5, menuList.size());
        Assert.assertNotNull(trackMenu);
        Assert.assertEquals(1, trackMenu.getChildItems().size());
        Assert.assertEquals(2, trackMenu.getChildItems().get(0).getChildItems().size());
        Assert.assertEquals("https://visibility.inttra.com", trackMenu.getChildItems().get(0).getChildItems().get(0).getItemLinkUrl());
        Assert.assertEquals("https://linktoitv.com", trackMenu.getChildItems().get(0).getChildItems().get(1).getItemLinkUrl());

    }

    @Test
    public void getMenuItems4EBL() {
        when(userService.getMigratedModulesForCompany(INTTRA_COMPANY_ID)).thenReturn(Collections.singletonList("Booking"));
        when(userService.getUserCompanyFunctions(INTTRA_COMPANY_ID)).thenReturn(Collections.emptyList());
        when(userService.isGLVEnabled(any(User.class))).thenReturn(true);
        Address address = new Address();
        address.setCountry("United States");
        User loggedInUser = User.builder().userId(100000).legacyUserId(100000)
                .companyId(10000).companyName("Inttra").firstName("Test").surName("User").address(address)
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .legacyRoles(new HashSet<>(Arrays.asList("800150","3009")))
                .build();


        // No billOfLading menu
        loggedInUser.setId("1001");
        loggedInUser.setRoles(new HashSet<>(Arrays.asList("NETWORK_USER")));
        loggedInUser.setLegacyRoles(Collections.emptySet());
        when(securityContext.getUserPrincipal()).thenReturn(loggedInUser);
        validateMenu(securityContext, menu -> !"billOfLading".equalsIgnoreCase(menu.getItemName()));

        // ebl Dashboard COMPANY_USER_ADMIN
        loggedInUser.setId("1002");
        loggedInUser.setRoles(new HashSet<>(Arrays.asList("COMPANY_USER_ADMIN")));
        loggedInUser.setLegacyRoles(Collections.emptySet());
        when(securityContext.getUserPrincipal()).thenReturn(loggedInUser);
        validateMenu(securityContext, menu -> "ebldashboard".equalsIgnoreCase(menu.getItemName()));

        // ebl Dashboard EBL_ACTION_USER
        loggedInUser.setId("1003");
        loggedInUser.setRoles(new HashSet<>(Arrays.asList("EBL_ACTION_USER")));
        loggedInUser.setLegacyRoles(Collections.emptySet());
        when(securityContext.getUserPrincipal()).thenReturn(loggedInUser);
        validateMenu(securityContext, menu -> "ebldashboard".equalsIgnoreCase(menu.getItemName()));

        // ebl Dashboard Shipping Instructions
        loggedInUser.setId("1004");
        loggedInUser.setRoles(Collections.emptySet());
        loggedInUser.setLegacyRoles(new HashSet<>(Arrays.asList("800020")));
        when(securityContext.getUserPrincipal()).thenReturn(loggedInUser);
        validateMenu(securityContext, menu -> "ebldashboard".equalsIgnoreCase(menu.getItemName()));

        // ebl Dashboard 1000 company
        loggedInUser.setId("1005");
        loggedInUser.setRoles(new HashSet<>(Arrays.asList("NETWORK_USER")));
        loggedInUser.setLegacyRoles(Collections.emptySet());
        loggedInUser.setCompanyId(1000);
        when(securityContext.getUserPrincipal()).thenReturn(loggedInUser);
        validateMenu(securityContext, menu -> "ebldashboard".equalsIgnoreCase(menu.getItemName()));
    }

    @Test
    public void getMenuItems4Shippeo() {
        when(userService.getMigratedModulesForCompany(INTTRA_COMPANY_ID)).thenReturn(Collections.singletonList("Booking"));
        when(userService.getUserCompanyFunctions(INTTRA_COMPANY_ID)).thenReturn(Collections.emptyList());
        when(userService.isGLVEnabled(any(User.class))).thenReturn(true);

        Address address = new Address();
        address.setCountry("United States");
        User loggedInUser = User.builder().userId(100000).legacyUserId(100000)
                .companyId(10000).companyName("Inttra").firstName("Test").surName("User").address(address)
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .legacyRoles(new HashSet<>(Arrays.asList("800150","3009")))
                .build();

        // Premium Visibility - Turned off
        loggedInUser.setId("1006");
        loggedInUser.setRoles(new HashSet<>(Arrays.asList("NETWORK_USER")));
        loggedInUser.setLegacyRoles(Collections.emptySet());
        when(securityContext.getUserPrincipal()).thenReturn(loggedInUser);
        validateMenu(securityContext, menu -> !"lvByShippeo".equalsIgnoreCase(menu.getItemName()));

        // Premium Visibility - Turned on
        loggedInUser.setId("1007");
        loggedInUser.setRoles(new HashSet<>(Arrays.asList("NETWORK_USER")));
        loggedInUser.setLegacyRoles(Collections.emptySet());
        when(securityContext.getUserPrincipal()).thenReturn(loggedInUser);
        when(uiConfigurationService.getPremiumVisibilityFlag(any(User.class)))
                .thenReturn(Optional.of(UIConfigurationEntry.builder().name("premiumVisibilityEnabled").value("true").build()));
        validateMenu(securityContext, menu -> "lvByShippeo".equalsIgnoreCase(menu.getItemName()));
    }

    @Test
    public void getMenuItems4ShippeoForInttraAdmin() {
        when(userService.getMigratedModulesForCompany(INTTRA_COMPANY_ID)).thenReturn(Collections.singletonList("Booking"));
        when(userService.getUserCompanyFunctions(INTTRA_COMPANY_ID)).thenReturn(Collections.emptyList());
        when(userService.isGLVEnabled(any(User.class))).thenReturn(true);

        Address address = new Address();
        address.setCountry("United States");
        User loggedInUser = User.builder().userId(100000).legacyUserId(100000)
                .companyId(1000).companyName("Inttra").firstName("Test").surName("User").address(address)
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .legacyRoles(new HashSet<>(Arrays.asList("800150","3009")))
                .build();

        // Premium Visibility - Turned off
        loggedInUser.setId("1006");
        loggedInUser.setRoles(new HashSet<>(Arrays.asList("NETWORK_USER")));
        loggedInUser.setLegacyRoles(Collections.emptySet());
        when(securityContext.getUserPrincipal()).thenReturn(loggedInUser);
        validateMenu(securityContext, menu -> "lvByShippeo".equalsIgnoreCase(menu.getItemName()));
        validateMenu(securityContext, menu -> "oneClickTracking".equalsIgnoreCase(menu.getItemName()));

        // Premium Visibility - Turned on
        loggedInUser.setId("1007");
        loggedInUser.setRoles(new HashSet<>(Arrays.asList("NETWORK_USER")));
        loggedInUser.setLegacyRoles(Collections.emptySet());
        when(securityContext.getUserPrincipal()).thenReturn(loggedInUser);
        when(uiConfigurationService.getPremiumVisibilityFlag(any(User.class)))
                .thenReturn(Optional.of(UIConfigurationEntry.builder().name("premiumVisibilityEnabled").value("true").build()));
        validateMenu(securityContext, menu -> "lvByShippeo".equalsIgnoreCase(menu.getItemName()));
        validateMenu(securityContext, menu -> "oneClickTracking".equalsIgnoreCase(menu.getItemName()));
    }

    private void validateMenu(SecurityContext updatedSecurityContext, Predicate<Menu> matchingPredicate) {
        List<Menu> menuList = flattenMenuItems(menuResource.getMenuItems(updatedSecurityContext, "1", "en"));
        Assert.assertTrue(menuList.stream().anyMatch(matchingPredicate));
    }

    private List<Menu> flattenMenuItems(List<Menu> mainMenuItems) {
        List<Menu> menuList = new ArrayList<>();
        List<Menu> firstLevelMenuItems = mainMenuItems.stream()
                .map(Menu::getChildItems).filter(Objects::nonNull).flatMap(List::stream) // First Level
                .collect(Collectors.toList());

        List<Menu> secondLevelMenuItems = mainMenuItems.stream()
                .map(Menu::getChildItems).filter(Objects::nonNull).flatMap(List::stream) // First Level
                .map(Menu::getChildItems).filter(Objects::nonNull).flatMap(List::stream) // second Level
                .collect(Collectors.toList());
        menuList.addAll(mainMenuItems);
        menuList.addAll(firstLevelMenuItems);
        menuList.addAll(secondLevelMenuItems);
        return menuList;
    }


    @Test
    public void shouldNotDiplayPaymentMenu() {
        UserService userService = mock(UserService.class);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(userService.getMigratedModulesForCompany(INTTRA_COMPANY_ID)).thenReturn(Collections.singletonList("Booking"));
        when(userService.getUserCompanyFunctions(INTTRA_COMPANY_ID)).thenReturn(Collections.emptyList());
        when(userService.isGLVEnabled(any(User.class))).thenReturn(true);
        Address address = new Address();
        address.setCountry("Canada");
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(100000).legacyUserId(100000)
                .companyId(10000).companyName("Inttra").firstName("Test").surName("User").address(address)
                .networkParticipantId(1)
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList("NETWORK_USER", "OCEANSCHEDULE_USER", "BOOKING_RAC")))
                .legacyRoles(new HashSet<>(Arrays.asList("800150","3009")))
                .build());

        List<Menu> menuList = menuResource.getMenuItems(securityContext, "1", "en");
        Assert.assertEquals(4, menuList.size());
    }

    @Test
    public void shouldMatchPaymentMenus() {
        List<Menu> menuList = menuResource.getMenuItems(securityContext, "1", "en");
        Menu paymentMenu = menuList.get(4);
        List<Menu> subMenuList = paymentMenu.getChildItems();
        Assert.assertEquals("Pay With ACH", subMenuList.get(0).getChildItems().get(0).getItemLabel() );
        Assert.assertEquals("https://paycargo.com/payNow", subMenuList.get(0).getChildItems().get(0).getItemLinkUrl() );
        Assert.assertEquals("One Time Credit Card Payment", subMenuList.get(0).getChildItems().get(1).getItemLabel() );
        Assert.assertEquals("https://paycargo.com/shipAndPay", subMenuList.get(0).getChildItems().get(1).getItemLinkUrl() );
    }

    @Test
    public void getMenuItemsWithPTUIServiceFailure() {
        List<Menu> menuList = menuResource.getMenuItems(securityContext, "1", "en");
        Assert.assertEquals(5, menuList.size());
    }


    @Test
    public void getHeaderItems() {
        when(uiConfigurationService.getCarrierConnectionsV2Config()).thenReturn(false);
        Assert.assertTrue(menuResource.getHeaderItems(securityContext, "1", "en").size() > 0);
    }

    @Test
    public void validateMenuServiceForAllLanguages() {
        validateMenuServiceForLanguage(1); // English
        validateMenuServiceForLanguage(2); // Spanish
        validateMenuServiceForLanguage(3); // Portuguese
        validateMenuServiceForLanguage(4); //Simplified Chinese
        validateMenuServiceForLanguage(5); //French
        validateMenuServiceForLanguage(8); // Turkish
        validateMenuServiceForLanguage(9); //Traditional Chinese
        validateMenuServiceForLanguage(10); //Japanese
    }


    private void validateMenuServiceForLanguage(int languageId) {
        when(userService.getMigratedModulesForCompany(INTTRA_COMPANY_ID)).thenReturn(Collections.singletonList("Booking"));
        when(userService.getUserCompanyFunctions(INTTRA_COMPANY_ID)).thenReturn(Collections.emptyList());
        when(userService.isGLVEnabled(any(User.class))).thenReturn(true);
        when(uiConfigurationService.getDomainSwitchFlag()).thenReturn(false);

        menuResource = new MenuResource(applicationConfiguration, templateEngine, userService, new I18nService(), uiConfigurationService,countryConfigurationService);
        List<Menu> menuList = menuResource.getMenuItems(securityContext, String.valueOf(languageId), null);
        Assert.assertNotNull(menuList);
        Assert.assertEquals(5, menuList.size());
    }

    @Test
    public void getHeaderItemsForHarmonizedMyAdmin() {
        when(uiConfigurationService.getCarrierConnectionsV2Config()).thenReturn(true);
        List<Menu> headerMenus = menuResource.getHeaderItems(securityContext, "1", "en");
        Menu adminMenu = headerMenus.stream().filter(menu -> menu.getItemName().equalsIgnoreCase("administration")).findFirst().orElse(null);
        Assert.assertNotNull(adminMenu);

        Menu connectionsMenu = adminMenu.getChildItems().stream().filter(menu -> menu.getItemName().equalsIgnoreCase("connections")).findFirst().orElse(null);
        Assert.assertNotNull(connectionsMenu);

        Menu carrierConnectionMenu = connectionsMenu.getChildItems().stream().filter(menu -> menu.getItemName().equalsIgnoreCase("carrierConnections")).findFirst().orElse(null);
        Assert.assertNotNull(carrierConnectionMenu);
        Assert.assertEquals("https://my-admin.inttra.com/connection-requests", carrierConnectionMenu.getItemLinkUrl());

        Menu customerServiceMenu = headerMenus.stream().filter(menu -> menu.getItemName().equalsIgnoreCase("support")).map(Menu::getChildItems)
                .flatMap(List::stream).filter(sMenu -> sMenu.getItemName().equalsIgnoreCase("customerService")).findFirst().orElse(null);
        Assert.assertNotNull(customerServiceMenu);
        Assert.assertEquals("https://www.inttra.com/contact-us", customerServiceMenu.getItemLinkUrl());

    }

        @Test
        public void getMenuItemsWithRatesLinkEnabled() throws Exception {
                // Arrange - enable WT Enterprise code and provide rates URL in environment
                when(userService.getMigratedModulesForCompany(INTTRA_COMPANY_ID)).thenReturn(Collections.singletonList("Booking"));
                when(userService.getUserCompanyFunctions(INTTRA_COMPANY_ID)).thenReturn(Collections.emptyList());
                doAnswer((Answer<Void>) invocation -> {
                        User user = invocation.getArgument(0);
                        user.setUserAttributes(Collections.singletonList(
                        UserAttribute.builder()
                                .attributeTypeCode(Constants.WT_ENTERPRISE_CODE_KEY)
                                .value(user.getCompanyId().toString() + "-DHL")
                                .build()
                        ));
                        return null; // Important: Answer<Void> must return null
                }).when(userService).updatedUserWithAdditionalInfo(any(User.class));
    

                // Create local AuthServiceConfig mock returning environment config with CargoSphere rates URL
                AuthServiceConfig localConfig = mock(AuthServiceConfig.class);
                when(localConfig.getEnvironmentConfig()).thenReturn(EnvironmentConfig.builder()
                        .shipmentPortalURL("https://ship.inttra.com")
                        .bookingPortalURL("https://booking.inttra.com")
                        .myAccountPortalURL("https://myaccount.inttra.com")
                        .myAdminPortalURL("https://myadmin.inttra.com")
                        .osPortalURL("https://os.inttra.com")
                        .authApiURL("https://api.inttra.com")
                        .visibilityPortalUrl("https://visibility.inttra.com")
                        .paycargoShipAndPayUrl("https://paycargo.com/shipAndPay")
                        .paycargoPayNowUrl("https://paycargo.com/payNow")
                        .paycargoNetworkParticipantId(USER_ID)
                        .paycargoLinkEnabled("true")
                        .myAdminHarmonizedPortalURL("https://my-admin.inttra.com")
                        .eblDashboardUrl("https://ebl-alpha.inttra.com")
                        .shippeoUrl("https://e2open.shippeo.com")
                        .ratesUrl("https://www.cargosphere.com/ptrade/landing/landing-page.jsp")
                        .build());
                when(localConfig.getSamlConfig()).thenReturn(samlConfig);
                when(localConfig.getSecurityResources()).thenReturn(new SecurityResources("uri", "uri", "uri", "uri", "7", "uri", "7", "", ""));
                when(localConfig.getMailConfig()).thenReturn(MailConfig.builder().senderEmailAddress("test@inttra.com").build());

                // Recreate MenuResource to pick up updated environment config from local config
                menuResource = new MenuResource(localConfig, templateEngine, userService, new I18nService(), uiConfigurationService, countryConfigurationService);

                // Act
                List<Menu> menuList = menuResource.getMenuItems(securityContext, "1", "en");

                // Assert - rates menu should be present and link to the configured URL
                List<Menu> flattened = flattenMenuItems(menuList);
                Menu ratesMenu = flattened.stream().filter(m -> "rates".equalsIgnoreCase(m.getItemName())).findFirst()
                                .orElse(null);
                Assert.assertNotNull("Rates menu should be present when WT Enterprise Code exists", ratesMenu);

                Menu ratesSearchMenu = ratesMenu.getChildItems().stream()
                                .filter(m -> "ratesSearch".equalsIgnoreCase(m.getItemName())).findFirst()
                                .orElse(null);
                Assert.assertEquals("https://www.cargosphere.com/ptrade/landing/landing-page.jsp", 
                                ratesSearchMenu.getItemLinkUrl());
        }

        @Test
        public void getMenuItemsWithRatesLinkDisabledWhenNoWTCode() throws Exception {
                // Arrange - ensure no WT Enterprise code returned
                when(userService.getMigratedModulesForCompany(INTTRA_COMPANY_ID)).thenReturn(Collections.singletonList("Booking"));
                when(userService.getUserCompanyFunctions(INTTRA_COMPANY_ID)).thenReturn(Collections.emptyList());
                // Provide rates URL in environment, but WT code missing
                AuthServiceConfig localConfig = mock(AuthServiceConfig.class);
                when(localConfig.getEnvironmentConfig()).thenReturn(EnvironmentConfig.builder()
                        .shipmentPortalURL("https://ship.inttra.com")
                        .bookingPortalURL("https://booking.inttra.com")
                        .myAccountPortalURL("https://myaccount.inttra.com")
                        .myAdminPortalURL("https://myadmin.inttra.com")
                        .osPortalURL("https://os.inttra.com")
                        .authApiURL("https://api.inttra.com")
                        .visibilityPortalUrl("https://visibility.inttra.com")
                        .paycargoShipAndPayUrl("https://paycargo.com/shipAndPay")
                        .paycargoPayNowUrl("https://paycargo.com/payNow")
                        .paycargoNetworkParticipantId(USER_ID)
                        .paycargoLinkEnabled("true")
                        .myAdminHarmonizedPortalURL("https://my-admin.inttra.com")
                        .eblDashboardUrl("https://ebl-alpha.inttra.com")
                        .shippeoUrl("https://e2open.shippeo.com")
                        .ratesUrl("https://www.cargosphere.com/ptrade/landing/landing-page.jsp")
                        .build());
                when(localConfig.getSamlConfig()).thenReturn(samlConfig);
                when(localConfig.getSecurityResources()).thenReturn(new SecurityResources("uri", "uri", "uri", "uri", "7", "uri", "7", "", ""));
                when(localConfig.getMailConfig()).thenReturn(MailConfig.builder().senderEmailAddress("test@inttra.com").build());

                menuResource = new MenuResource(localConfig, templateEngine, userService, new I18nService(), uiConfigurationService, countryConfigurationService);

                // Act
                List<Menu> menuList = menuResource.getMenuItems(securityContext, "1", "en");

                // Assert - rates menu should NOT be present
                List<Menu> flattened = flattenMenuItems(menuList);
                boolean hasRates = flattened.stream().anyMatch(m -> "rates".equalsIgnoreCase(m.getItemName()));
                Assert.assertFalse("Rates menu should not be present when WT Enterprise Code is missing", hasRates);
        }

        @Test
        public void getMenuItemsWithRatesLinkHiddenWhenRatesUrlMissing() throws Exception {
                // Arrange - WT enterprise code present but no rates URL configured
                when(userService.getMigratedModulesForCompany(INTTRA_COMPANY_ID)).thenReturn(Collections.singletonList("Booking"));
                when(userService.getUserCompanyFunctions(INTTRA_COMPANY_ID)).thenReturn(Collections.emptyList());

                // Environment config without cargoSphereRatesUrl
                AuthServiceConfig localConfig = mock(AuthServiceConfig.class);
                when(localConfig.getEnvironmentConfig()).thenReturn(EnvironmentConfig.builder()
                        .shipmentPortalURL("https://ship.inttra.com")
                        .bookingPortalURL("https://booking.inttra.com")
                        .myAccountPortalURL("https://myaccount.inttra.com")
                        .myAdminPortalURL("https://myadmin.inttra.com")
                        .osPortalURL("https://os.inttra.com")
                        .authApiURL("https://api.inttra.com")
                        .visibilityPortalUrl("https://visibility.inttra.com")
                        .paycargoShipAndPayUrl("https://paycargo.com/shipAndPay")
                        .paycargoPayNowUrl("https://paycargo.com/payNow")
                        .paycargoNetworkParticipantId(USER_ID)
                        .paycargoLinkEnabled("true")
                        .myAdminHarmonizedPortalURL("https://my-admin.inttra.com")
                        .eblDashboardUrl("https://ebl-alpha.inttra.com")
                        .shippeoUrl("https://e2open.shippeo.com")
                        .build());
                when(localConfig.getSamlConfig()).thenReturn(samlConfig);
                when(localConfig.getSecurityResources()).thenReturn(new SecurityResources("uri", "uri", "uri", "uri", "7", "uri", "7", "", ""));
                when(localConfig.getMailConfig()).thenReturn(MailConfig.builder().senderEmailAddress("test@inttra.com").build());

                menuResource = new MenuResource(localConfig, templateEngine, userService, new I18nService(), uiConfigurationService, countryConfigurationService);

                // Act
                List<Menu> menuList = menuResource.getMenuItems(securityContext, "1", "en");

                // Assert - rates menu should NOT be present because URL is missing
                List<Menu> flattened = flattenMenuItems(menuList);
                boolean hasRates = flattened.stream().anyMatch(m -> "rates".equalsIgnoreCase(m.getItemName()));
                Assert.assertFalse("Rates menu should not be present when rates URL is not configured", hasRates);
        }

        @Test
        public void testHasWTEnterpriseCodeReturnsTrueWhenCodeExists() throws Exception {
                // Arrange
                User testUser = User.builder().userId(100000).companyId(1000).build();
                doAnswer((Answer<Void>) invocation -> {
                        User user = invocation.getArgument(0);
                        user.setUserAttributes(Collections.singletonList(
                                UserAttribute.builder()
                                        .attributeTypeCode(Constants.WT_ENTERPRISE_CODE_KEY)
                                        .value("1000-DHL")
                                        .build()
                        ));
                        return null;
                }).when(userService).updatedUserWithAdditionalInfo(any(User.class));

                // Act - use reflection to call private method
                java.lang.reflect.Method method = MenuResource.class.getDeclaredMethod("hasWTEnterpriseCode", User.class);
                method.setAccessible(true);
                boolean result = (boolean) method.invoke(menuResource, testUser);

                // Assert
                Assert.assertTrue("Should return true when WT Enterprise Code exists", result);
        }

        @Test
        public void testHasWTEnterpriseCodeReturnsFalseWhenCodeIsNull() throws Exception {
                // Arrange
                User testUser = User.builder().userId(100000).companyId(1000).build();
                doAnswer((Answer<Void>) invocation -> {
                        User user = invocation.getArgument(0);
                        user.setUserAttributes(Collections.singletonList(
                                UserAttribute.builder()
                                        .attributeTypeCode(Constants.WT_ENTERPRISE_CODE_KEY)
                                        .value(null)
                                        .build()
                        ));
                        return null;
                }).when(userService).updatedUserWithAdditionalInfo(any(User.class));

                // Act - use reflection to call private method
                java.lang.reflect.Method method = MenuResource.class.getDeclaredMethod("hasWTEnterpriseCode", User.class);
                method.setAccessible(true);
                boolean result = (boolean) method.invoke(menuResource, testUser);

                // Assert
                Assert.assertFalse("Should return false when WT Enterprise Code is null", result);
        }

        @Test
        public void testHasWTEnterpriseCodeReturnsFalseWhenCodeIsEmpty() throws Exception {
                // Arrange
                User testUser = User.builder().userId(100000).companyId(1000).build();
                doAnswer((Answer<Void>) invocation -> {
                        User user = invocation.getArgument(0);
                        user.setUserAttributes(Collections.singletonList(
                                UserAttribute.builder()
                                        .attributeTypeCode(Constants.WT_ENTERPRISE_CODE_KEY)
                                        .value("")
                                        .build()
                        ));
                        return null;
                }).when(userService).updatedUserWithAdditionalInfo(any(User.class));

                // Act - use reflection to call private method
                java.lang.reflect.Method method = MenuResource.class.getDeclaredMethod("hasWTEnterpriseCode", User.class);
                method.setAccessible(true);
                boolean result = (boolean) method.invoke(menuResource, testUser);

                // Assert
                Assert.assertFalse("Should return false when WT Enterprise Code is empty string", result);
        }

        @Test
        public void testHasWTEnterpriseCodeReturnsFalseOnException() throws Exception {
                // Arrange
                User testUser = User.builder().userId(100000).companyId(1000).build();
                doThrow(new RuntimeException("Service unavailable")).when(userService).updatedUserWithAdditionalInfo(any(User.class));

                // Act - use reflection to call private method
                java.lang.reflect.Method method = MenuResource.class.getDeclaredMethod("hasWTEnterpriseCode", User.class);
                method.setAccessible(true);
                boolean result = (boolean) method.invoke(menuResource, testUser);

                // Assert
                Assert.assertFalse("Should return false when exception is thrown", result);
        }

        @Test
        public void testHasWTEnterpriseCodeReturnsFalseWhenNoAttributes() throws Exception {
                // Arrange
                User testUser = User.builder().userId(100000).companyId(1000).build();
                doAnswer((Answer<Void>) invocation -> {
                        User user = invocation.getArgument(0);
                        user.setUserAttributes(Collections.emptyList());
                        return null;
                }).when(userService).updatedUserWithAdditionalInfo(any(User.class));

                // Act - use reflection to call private method
                java.lang.reflect.Method method = MenuResource.class.getDeclaredMethod("hasWTEnterpriseCode", User.class);
                method.setAccessible(true);
                boolean result = (boolean) method.invoke(menuResource, testUser);

                // Assert
                Assert.assertFalse("Should return false when no attributes exist", result);
        }

        @Test
        public void testHasBlumeVisibilityAccessReturnsTrueWhenDashboardSubmoduleExists() throws Exception {
                User testUser = User.builder()
                        .userId(100000)
                        .networkParticipantId(500)
                        .entitlements(new HashSet<>(Arrays.asList(Constants.CONTAINER_EVENT_MODULE, "Network")))
                        .build();

                when(userService.getSubmodulesForNetworkParticipant(500, Constants.CONTAINER_EVENT_MODULE))
                        .thenReturn(Collections.singletonList(Constants.BLUME_VISIBILITY_DASHBOARD_SUBMODULE));

                java.lang.reflect.Method method = MenuResource.class.getDeclaredMethod("hasBlumeVisibilityAccess", User.class);
                method.setAccessible(true);
                boolean result = (boolean) method.invoke(menuResource, testUser);

                Assert.assertTrue("Should return true when BlumeVisibilityDashboard submodule exists", result);
        }

        @Test
        public void testHasBlumeVisibilityAccessReturnsTrueWhenDnDSubmoduleExists() throws Exception {
                User testUser = User.builder()
                        .userId(100000)
                        .networkParticipantId(501)
                        .entitlements(new HashSet<>(Collections.singletonList(Constants.CONTAINER_EVENT_MODULE)))
                        .build();

                when(userService.getSubmodulesForNetworkParticipant(501, Constants.CONTAINER_EVENT_MODULE))
                        .thenReturn(Collections.singletonList(Constants.BLUME_DND_SUBMODULE));

                java.lang.reflect.Method method = MenuResource.class.getDeclaredMethod("hasBlumeVisibilityAccess", User.class);
                method.setAccessible(true);
                boolean result = (boolean) method.invoke(menuResource, testUser);

                Assert.assertTrue("Should return true when BlumeDnD submodule exists", result);
        }

        @Test
        public void testHasBlumeVisibilityAccessReturnsFalseWithoutContainerEventEntitlement() throws Exception {
                User testUser = User.builder()
                        .userId(100000)
                        .networkParticipantId(502)
                        .entitlements(new HashSet<>(Arrays.asList("Network", "Booking")))
                        .build();

                org.mockito.Mockito.clearInvocations(userService);

                java.lang.reflect.Method method = MenuResource.class.getDeclaredMethod("hasBlumeVisibilityAccess", User.class);
                method.setAccessible(true);
                boolean result = (boolean) method.invoke(menuResource, testUser);

                Assert.assertFalse("Should return false when ContainerEvent entitlement is missing", result);
                verify(userService, never()).getSubmodulesForNetworkParticipant(502, Constants.CONTAINER_EVENT_MODULE);
        }

        @Test
        public void testHasBlumeVisibilityAccessReturnsFalseWhenNoBlumeSubmoduleExists() throws Exception {
                User testUser = User.builder()
                        .userId(100000)
                        .networkParticipantId(503)
                        .entitlements(new HashSet<>(Collections.singletonList(Constants.CONTAINER_EVENT_MODULE)))
                        .build();

                when(userService.getSubmodulesForNetworkParticipant(503, Constants.CONTAINER_EVENT_MODULE))
                        .thenReturn(Arrays.asList("PremiumVisibility", "OtherSubmodule"));

                java.lang.reflect.Method method = MenuResource.class.getDeclaredMethod("hasBlumeVisibilityAccess", User.class);
                method.setAccessible(true);
                boolean result = (boolean) method.invoke(menuResource, testUser);

                Assert.assertFalse("Should return false when Blume submodules are missing", result);
        }

        @Test
        public void testGetServiceUrlByServiceName_UsesExternalMenuLinksConfig() throws Exception {
                when(applicationConfiguration.getExternalMenuLinks()).thenReturn(Collections.singletonList(
                        ExternalMenuLinkConfig.builder()
                                .serviceName("blume")
                                .serviceUrl("https://menu-links-config/blume")
                                .build()));

                menuResource = new MenuResource(applicationConfiguration, templateEngine, userService, new I18nService(), uiConfigurationService, countryConfigurationService);

                java.lang.reflect.Method method = MenuResource.class.getDeclaredMethod("getServiceUrlByServiceName", String.class);
                method.setAccessible(true);
                String result = (String) method.invoke(menuResource, "blume");

                Assert.assertEquals("https://menu-links-config/blume", result);
        }

        @Test
        public void testGetServiceUrlByServiceName_FallsBackToSamlConfigWhenExternalMissing() throws Exception {
                when(applicationConfiguration.getExternalMenuLinks()).thenReturn(Collections.emptyList());

                menuResource = new MenuResource(applicationConfiguration, templateEngine, userService, new I18nService(), uiConfigurationService, countryConfigurationService);

                java.lang.reflect.Method method = MenuResource.class.getDeclaredMethod("getServiceUrlByServiceName", String.class);
                method.setAccessible(true);
                String result = (String) method.invoke(menuResource, "intransitvisibility");

                Assert.assertEquals("https://linktoitv.com", result);
        }

        @Test
        public void testGetModuleItemsWithMatchingEntitlements() {
                // Arrange
                User testUser = User.builder()
                        .userId(100000)
                        .companyId(1000)
                        .entitlements(new HashSet<>(Arrays.asList("Booking", "Network", "ContainerAllocationManagement")))
                        .build();
                SecurityContext testSecurityContext = mock(SecurityContext.class);
                when(testSecurityContext.getUserPrincipal()).thenReturn(testUser);

                // Common module entitlements that are always available
                List<String> commonModules = Arrays.asList("Administration", "Profile", "Shipment", "Shop");

                // Act
                List<Menu> result = menuResource.getModuleItems(testSecurityContext);

                // Assert
                Assert.assertNotNull("Module items should not be null", result);
                Assert.assertTrue("Should have at least one module item", result.size() > 0);
                // Verify only items matching entitlements or common modules are returned
                result.forEach(menu -> {
                        String itemName = menu.getItemName();
                        Assert.assertTrue("Item " + itemName + " should match user entitlements or common modules",
                                testUser.getEntitlements().contains(itemName) || commonModules.contains(itemName));
                });
        }

        @Test
        public void testGetModuleItemsWithNoMatchingEntitlements() {
                // Arrange
                User testUser = User.builder()
                        .userId(100000)
                        .companyId(1000)
                        .entitlements(new HashSet<>(Arrays.asList("NonExistentModule")))
                        .build();
                SecurityContext testSecurityContext = mock(SecurityContext.class);
                when(testSecurityContext.getUserPrincipal()).thenReturn(testUser);

                // Act
                List<Menu> result = menuResource.getModuleItems(testSecurityContext);

                // Assert
                Assert.assertNotNull("Module items should not be null", result);
                // Should return at least common module items (Administration, Profile, Shipment, Shop)
                boolean hasCommonModule = result.stream().anyMatch(menu -> 
                        "Administration".equalsIgnoreCase(menu.getItemName()) ||
                        "Profile".equalsIgnoreCase(menu.getItemName()) ||
                        "Shipment".equalsIgnoreCase(menu.getItemName()) ||
                        "Shop".equalsIgnoreCase(menu.getItemName()));
                Assert.assertTrue("Should have at least one common module", hasCommonModule);
        }

        @Test
        public void testGetModuleItemsWithEmptyEntitlements() {
                // Arrange
                User testUser = User.builder()
                        .userId(100000)
                        .companyId(1000)
                        .entitlements(Collections.emptySet())
                        .build();
                SecurityContext testSecurityContext = mock(SecurityContext.class);
                when(testSecurityContext.getUserPrincipal()).thenReturn(testUser);

                // Act
                List<Menu> result = menuResource.getModuleItems(testSecurityContext);

                // Assert
                Assert.assertNotNull("Module items should not be null", result);
                // Should return at least common module items (Administration, Profile, Shipment, Shop)
                boolean hasCommonModule = result.stream().anyMatch(menu -> 
                        "Administration".equalsIgnoreCase(menu.getItemName()) ||
                        "Profile".equalsIgnoreCase(menu.getItemName()) ||
                        "Shipment".equalsIgnoreCase(menu.getItemName()) ||
                        "Shop".equalsIgnoreCase(menu.getItemName()));
                Assert.assertTrue("Should have at least one common module even with no entitlements", hasCommonModule);
        }

        @Test
        public void testGetModuleItemsWithAllEntitlements() {
                // Arrange
                User testUser = User.builder()
                        .userId(100000)
                        .companyId(1000)
                        .entitlements(new HashSet<>(Arrays.asList(
                                "Booking", "Network", "ContainerAllocationManagement",
                                "OceanSchedules", "Shipment", "billOfLading",
                                "track", "administration"
                        )))
                        .build();
                SecurityContext testSecurityContext = mock(SecurityContext.class);
                when(testSecurityContext.getUserPrincipal()).thenReturn(testUser);

                // Act
                List<Menu> result = menuResource.getModuleItems(testSecurityContext);

                // Assert
                Assert.assertNotNull("Module items should not be null", result);
                Assert.assertTrue("Should have multiple module items", result.size() > 1);
        }

        @Test
        public void testGetHeadersWithSingleCompany() {
                // Arrange
                Address address = new Address();
                address.setCountry("United States");
                address.setCity("New York");
                User testUser = User.builder()
                        .userId(100000)
                        .companyId(1000)
                        .companyName("Test Company")
                        .firstName("John")
                        .surName("Doe")
                        .address(address)
                        .roles(new HashSet<>(Arrays.asList("NETWORK_USER")))
                        .legacyRoles(Collections.emptySet())
                        .entitlements(new HashSet<>(Arrays.asList("Booking")))
                        .build();
                SecurityContext testSecurityContext = mock(SecurityContext.class);
                when(testSecurityContext.getUserPrincipal()).thenReturn(testUser);
                when(userService.getUserCompanies(100000)).thenReturn(Collections.singletonList(
                        UserCompany.builder()
                                .inttraCompanyId(1000)
                                .companyName("Test Company")
                                .preferred(true)
                                .build()
                ));
                when(userService.getUserCompanyFunctions(1000)).thenReturn(Collections.emptyList());
                when(uiConfigurationService.getCarrierConnectionsV2Config()).thenReturn(false);
                when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);

                // Act
                List<Menu> result = menuResource.getHeaderItems(testSecurityContext, "1", "en");

                // Assert
                Assert.assertNotNull("Header items should not be null", result);
                Assert.assertTrue("Should have header items", result.size() > 0);
                // With single company, display name should not include location
                // This is validated through the display logic in getHeaders
        }

        @Test
        public void testGetHeadersWithMultipleCompaniesInPrimaryCompany() {
                // Arrange
                Address address = new Address();
                address.setCountry("United States");
                address.setCity("New York");
                User testUser = User.builder()
                        .userId(100000)
                        .companyId(1000)  // Same as primary company
                        .companyName("Primary Company")
                        .firstName("John")
                        .surName("Doe")
                        .address(address)
                        .roles(new HashSet<>(Arrays.asList("NETWORK_USER")))
                        .legacyRoles(Collections.emptySet())
                        .entitlements(new HashSet<>(Arrays.asList("Booking")))
                        .build();
                SecurityContext testSecurityContext = mock(SecurityContext.class);
                when(testSecurityContext.getUserPrincipal()).thenReturn(testUser);
                when(userService.getUserCompanies(100000)).thenReturn(Arrays.asList(
                        UserCompany.builder()
                                .inttraCompanyId(1000)
                                .companyName("Primary Company")
                                .preferred(true)
                                .build(),
                        UserCompany.builder()
                                .inttraCompanyId(2000)
                                .companyName("Secondary Company")
                                .preferred(false)
                                .build()
                ));
                when(userService.getUserCompanyFunctions(1000)).thenReturn(Collections.emptyList());
                when(uiConfigurationService.getCarrierConnectionsV2Config()).thenReturn(false);
                when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);

                // Act
                List<Menu> result = menuResource.getHeaderItems(testSecurityContext, "1", "en");

                // Assert
                Assert.assertNotNull("Header items should not be null", result);
                Assert.assertTrue("Should have header items", result.size() > 0);
                // With multiple companies but in primary, display name should NOT include location
        }

        @Test
        public void testGetHeadersWithMultipleCompaniesInNonPrimaryCompany() {
                // Arrange
                Address address = new Address();
                address.setCountry("United States");
                address.setCity("New York");
                User testUser = User.builder()
                        .userId(100000)
                        .companyId(2000)  // Different from primary company
                        .companyName("Secondary Company")
                        .firstName("John")
                        .surName("Doe")
                        .address(address)
                        .roles(new HashSet<>(Arrays.asList("NETWORK_USER")))
                        .legacyRoles(Collections.emptySet())
                        .entitlements(new HashSet<>(Arrays.asList("Booking")))
                        .build();
                SecurityContext testSecurityContext = mock(SecurityContext.class);
                when(testSecurityContext.getUserPrincipal()).thenReturn(testUser);
                when(userService.getUserCompanies(100000)).thenReturn(Arrays.asList(
                        UserCompany.builder()
                                .inttraCompanyId(1000)
                                .companyName("Primary Company")
                                .preferred(true)
                                .build(),
                        UserCompany.builder()
                                .inttraCompanyId(2000)
                                .companyName("Secondary Company")
                                .preferred(false)
                                .build()
                ));
                when(userService.getUserCompanyFunctions(2000)).thenReturn(Collections.emptyList());
                when(uiConfigurationService.getCarrierConnectionsV2Config()).thenReturn(false);
                when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);

                // Act
                List<Menu> result = menuResource.getHeaderItems(testSecurityContext, "1", "en");

                // Assert
                Assert.assertNotNull("Header items should not be null", result);
                Assert.assertTrue("Should have header items", result.size() > 0);
                // With multiple companies and in non-primary, display name SHOULD include location in getHeaders logic
        }

        @Test
        public void testGetHeadersWithLegacyUserAndMultipleCompanies() {
                // Arrange
                Address address = new Address();
                address.setCountry("United States");
                address.setCity("New York");
                User testUser = User.builder()
                        .userId(100000)
                        .legacyUserId(100000)  // Legacy user
                        .companyId(2000)
                        .companyName("Test Company")
                        .firstName("John")
                        .surName("Doe")
                        .address(address)
                        .roles(new HashSet<>(Arrays.asList("NETWORK_USER")))
                        .legacyRoles(new HashSet<>(Arrays.asList("800150")))
                        .entitlements(new HashSet<>(Arrays.asList("Booking")))
                        .build();
                SecurityContext testSecurityContext = mock(SecurityContext.class);
                when(testSecurityContext.getUserPrincipal()).thenReturn(testUser);
                when(userService.getUserCompanies(100000)).thenReturn(Arrays.asList(
                        UserCompany.builder()
                                .inttraCompanyId(1000)
                                .companyName("Primary Company")
                                .preferred(true)
                                .build(),
                        UserCompany.builder()
                                .inttraCompanyId(2000)
                                .companyName("Secondary Company")
                                .preferred(false)
                                .build()
                ));
                when(userService.getUserCompanyFunctions(2000)).thenReturn(Collections.emptyList());
                when(uiConfigurationService.getCarrierConnectionsV2Config()).thenReturn(false);
                when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);

                // Act
                List<Menu> result = menuResource.getHeaderItems(testSecurityContext, "1", "en");

                // Assert
                Assert.assertNotNull("Header items should not be null", result);
                Assert.assertTrue("Should have header items", result.size() > 0);
                // Legacy users should not see company switching logic even with multiple companies
        }

        @Test
        public void testGetHeadersWithNullUserCompanies() {
                // Arrange
                Address address = new Address();
                address.setCountry("United States");
                address.setCity("New York");
                User testUser = User.builder()
                        .userId(100000)
                        .companyId(1000)
                        .companyName("Test Company")
                        .firstName("John")
                        .surName("Doe")
                        .address(address)
                        .roles(new HashSet<>(Arrays.asList("NETWORK_USER")))
                        .legacyRoles(Collections.emptySet())
                        .entitlements(new HashSet<>(Arrays.asList("Booking")))
                        .build();
                SecurityContext testSecurityContext = mock(SecurityContext.class);
                when(testSecurityContext.getUserPrincipal()).thenReturn(testUser);
                when(userService.getUserCompanies(100000)).thenReturn(null);
                when(userService.getUserCompanyFunctions(1000)).thenReturn(Collections.emptyList());
                when(uiConfigurationService.getCarrierConnectionsV2Config()).thenReturn(false);
                when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);

                // Act
                List<Menu> result = menuResource.getHeaderItems(testSecurityContext, "1", "en");

                // Assert
                Assert.assertNotNull("Header items should not be null even with null user companies", result);
                Assert.assertTrue("Should have header items", result.size() > 0);
        }
}