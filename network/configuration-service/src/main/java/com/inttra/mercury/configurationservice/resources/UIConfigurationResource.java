package com.inttra.mercury.configurationservice.resources;

import com.google.inject.Inject;
import com.inttra.mercury.configurationservice.persistence.aurora.UIConfigurationMapper;
import com.inttra.mercury.configurationservice.domain.UIConfigurationEntry;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.Map;
import java.util.stream.Collectors;

@Path("/ui-configuration")
@Slf4j
public class UIConfigurationResource {

    private UIConfigurationMapper uiConfigurationMapper;

    @Inject
    public UIConfigurationResource(UIConfigurationMapper uiConfigurationMapper) {
        this.uiConfigurationMapper = uiConfigurationMapper;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response get() {
        // convert list of entry to map
        Map<String, String> applicationConfigurations = uiConfigurationMapper.selectAll().stream()
            .collect(Collectors.toMap(UIConfigurationEntry::getName, UIConfigurationEntry::getValue));
        return Response.status(Response.Status.OK).entity(applicationConfigurations).build();
    }

    @GET
    @Path("/chatbot-config")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getChatbotConfig() {
        // convert list of entry to map
        Map<String, String> applicationConfigurations = uiConfigurationMapper.selectChatbotConfig().stream()
                .collect(Collectors.toMap(UIConfigurationEntry::getName, UIConfigurationEntry::getValue));
        return Response.status(Response.Status.OK).entity(applicationConfigurations).build();
    }

}
