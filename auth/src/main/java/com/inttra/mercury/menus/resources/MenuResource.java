package com.inttra.mercury.menus.resources;

import com.codahale.metrics.annotation.Timed;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.menus.model.Menu;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

@Singleton
@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class MenuResource {

    private List<Menu> menuItemsResponse;
    private List<Menu> headerItemsResponse;

    @Inject
    public MenuResource(ApplicationConfiguration applicationConfiguration) {
/*        try {
            ObjectMapper objectMapper = new ObjectMapper();
            String menuItemsResponseString = new String(Files.readAllBytes(Paths.get(ClassLoader.getSystemResource("menus/menuItemsResponse.json").toURI())));
            menuItemsResponse = objectMapper.readValue(menuItemsResponseString, new TypeReference<List<Menu>>(){});
            String headerItemsResponseString = new String(Files.readAllBytes(Paths.get(ClassLoader.getSystemResource("menus/headerItemsResponse.json").toURI())));
            headerItemsResponse = objectMapper.readValue(headerItemsResponseString, new TypeReference<List<Menu>>(){});
        } catch (IOException | URISyntaxException e) {
            e.printStackTrace();
        }*/
    }

    @GET
    @Timed
    @Path("/menu-items")
    public List<Menu> getMenuItems(@Context SecurityContext securityContext) {
        return menuItemsResponse;
    }

    @GET
    @Timed
    @Path("/header-items")
    public List<Menu> getHeaderItems(@Context SecurityContext securityContext) {
        return headerItemsResponse;
    }

}
