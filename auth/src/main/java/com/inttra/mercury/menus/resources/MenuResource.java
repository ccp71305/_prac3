package com.inttra.mercury.menus.resources;

import com.codahale.metrics.annotation.Timed;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Joiner;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.config.EnvironmentConfig;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.menus.model.Menu;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.utils.templateengine.TemplateEngine;
import freemarker.template.TemplateException;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.io.IOException;
import java.util.*;

@Singleton
@Path("/menus")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class MenuResource {

    public static final String LEGACY_BOOKING_MENU_NAME = "booking";
    public static final String NEW_BOOKING_MENU_NAME = "bookingNew";
    private List<Menu> menuItemsResponse;
    private List<Menu> headerItemsResponse;
    private List<Menu> moduleItemsResponse;

    private final String COMMON_MODULE_ENTITLEMENTS = " Administration Profile Shipment Shop";
    private final String BOOKING_MODULE_ENTITLEMENT = "Booking";

    private EnvironmentConfig environmentConfig;

    private TemplateEngine templateEngine;

    private UserService userService;

    @Inject
    public MenuResource(AuthServiceConfig authServiceConfig, TemplateEngine templateEngine, UserService userService) {
        this.templateEngine = templateEngine;

        try {
            this.environmentConfig = authServiceConfig.getEnvironmentConfig();
            this.userService = userService;

            ObjectMapper objectMapper = new ObjectMapper();
            String menuItemsResponseString = templateEngine.prepareMenuItemsResponseTemplate(environmentConfig);
            menuItemsResponse = objectMapper.readValue(menuItemsResponseString, new TypeReference<List<Menu>>(){});
            String headerItemsResponseString = templateEngine.prepareheaderItemsResponseTemplate(environmentConfig);
            headerItemsResponse = objectMapper.readValue(headerItemsResponseString, new TypeReference<List<Menu>>(){});
            String moduleItemsResponseString = templateEngine.prepareModuleItemsResponseTemplate(environmentConfig);
            moduleItemsResponse = objectMapper.readValue(moduleItemsResponseString, new TypeReference<List<Menu>>(){});
        } catch (IOException | TemplateException e) {
            e.printStackTrace();
        }
    }

    @GET
    @Timed
    @Path("/menu-items")
    public List<Menu> getMenuItems(@Context SecurityContext securityContext) {
        User loggedInUser = (User) securityContext.getUserPrincipal();
        String entitlements = Joiner.on(" ").join(loggedInUser.getEntitlements()) + COMMON_MODULE_ENTITLEMENTS;

        List<String> migratedModules = userService.getMigratedModulesForCompany(loggedInUser.getCompanyId());

        List<Menu> filteredMenuItems = new ArrayList<>();
        final String bookingMenuToFilter;

        if (entitlements.contains(BOOKING_MODULE_ENTITLEMENT) && migratedModules.contains(BOOKING_MODULE_ENTITLEMENT)) {
            bookingMenuToFilter = LEGACY_BOOKING_MENU_NAME;
        } else {
            bookingMenuToFilter = NEW_BOOKING_MENU_NAME;
        }

        menuItemsResponse.forEach(menu -> {
            if (!(menu.getItemName().equals(bookingMenuToFilter))) {
                filteredMenuItems.add(menu);
            }
        });

        return filteredMenuItems;
    }

    @GET
    @Timed
    @Path("/header-items")
    public List<Menu> getHeaderItems(@Context SecurityContext securityContext) {
        return headerItemsResponse;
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

}
