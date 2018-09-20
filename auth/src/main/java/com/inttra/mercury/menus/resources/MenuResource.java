package com.inttra.mercury.menus.resources;

import com.codahale.metrics.annotation.Timed;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.google.common.base.Joiner;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.config.EnvironmentConfig;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.menus.model.Menu;
import com.inttra.mercury.menus.model.MenuConfig;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.utils.templateengine.TemplateEngine;
import freemarker.template.TemplateException;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Singleton
@Path("/menus")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class MenuResource {
    private List<Menu> moduleItemsResponse;
    private final String COMMON_MODULE_ENTITLEMENTS = " Administration Profile Shipment Shop";

    private EnvironmentConfig environmentConfig;

    private TemplateEngine templateEngine;

    private UserService userService;

    private Cache<String, List<Menu>> menuCache;
    private Cache<String, List<Menu>> headerCache;

    @Inject
    public MenuResource(AuthServiceConfig authServiceConfig, TemplateEngine templateEngine, UserService userService) {
        this.templateEngine = templateEngine;

        try {
            this.environmentConfig = authServiceConfig.getEnvironmentConfig();
            this.userService = userService;

            ObjectMapper objectMapper = new ObjectMapper();
            String moduleItemsResponseString = templateEngine.prepareModuleItemsResponseTemplate(environmentConfig);
            moduleItemsResponse = objectMapper.readValue(moduleItemsResponseString, new TypeReference<List<Menu>>(){});

            menuCache = CacheBuilder.newBuilder().expireAfterWrite(5, TimeUnit.MINUTES).build();
            headerCache = CacheBuilder.newBuilder().expireAfterWrite(5, TimeUnit.MINUTES).build();
        } catch (IOException | TemplateException e) {
            e.printStackTrace();
        }
    }

    @GET
    @Timed
    @Path("/menu-items")
    public List<Menu> getMenuItems(@Context SecurityContext securityContext) {
        User loggedInUser = (User) securityContext.getUserPrincipal();

        String cacheKey = buildCacheKey(loggedInUser);
        List<Menu> menu = menuCache.getIfPresent(cacheKey);
        if (null != menu) {
            return menu;
        } else {
            menu = getMenus(loggedInUser);
            menuCache.put(cacheKey, menu);
            return menu;
        }
    }

    private List<Menu> getMenus(User loggedInUser) {
        try {
            String menuItemsResponseString = templateEngine.prepareMenuItemsResponseTemplate(MenuConfig.builder()
                    .environmentConfig(environmentConfig)
                    .roles(Joiner.on(" ").join(userService.getConsolidatedRoles(loggedInUser)))
                    .migratedModules(Joiner.on(" ").join(userService.getMigratedModulesForCompany(loggedInUser.getCompanyId())))
                    .entitlements(Joiner.on(" ").join(loggedInUser.getEntitlements()) + COMMON_MODULE_ENTITLEMENTS)
                    .companyFunction(Joiner.on(" ").join(userService.getUserCompanyFunctions(loggedInUser.getCompanyId())))
                    .build());

            return new ObjectMapper(new YAMLFactory()).readValue(menuItemsResponseString, new TypeReference<List<Menu>>(){});
        } catch (IOException | TemplateException e) {
            log.error("Menu template Processing Failure", e);
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    @GET
    @Timed
    @Path("/header-items")
    public List<Menu> getHeaderItems(@Context SecurityContext securityContext) {
        User loggedInUser = (User) securityContext.getUserPrincipal();
        String cacheKey = buildCacheKey(loggedInUser);
        List<Menu> header = headerCache.getIfPresent(cacheKey);
        if (null != header) {
            return header;
        } else {
            header = getHeaders(loggedInUser);
            headerCache.put(cacheKey, header);
            return header;
        }
    }

    private List<Menu> getHeaders(User loggedInUser) {
        MenuConfig menuConfig = MenuConfig.builder()
                .companyName(loggedInUser.getCompanyName())
                .inttraCompanyId(String.valueOf(loggedInUser.getCompanyId()))
                .userName(loggedInUser.getFirstName() + " " + loggedInUser.getSurName())
                .environmentConfig(environmentConfig)
                .roles(Joiner.on(" ").join(userService.getConsolidatedRoles(loggedInUser)))
                .companyFunction(Joiner.on(" ").join(userService.getUserCompanyFunctions(loggedInUser.getCompanyId())))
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

    private String buildCacheKey(User loggedInUser) {
        return "P" + loggedInUser.getId() + "C" + loggedInUser.getCompanyId();
    }
}
