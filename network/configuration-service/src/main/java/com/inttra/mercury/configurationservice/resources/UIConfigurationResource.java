package com.inttra.mercury.configurationservice.resources;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.configurationservice.persistence.aurora.UIConfigurationMapper;
import com.inttra.mercury.configurationservice.domain.UIConfigurationEntry;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Path("/ui-configuration")
@Slf4j
public class UIConfigurationResource {

    private static final String CARRIER_CONNECTIONS_V2_ENABLED = "carrierConnectionsV2Enabled";

    private UIConfigurationMapper uiConfigurationMapper;

    @Inject
    public UIConfigurationResource(UIConfigurationMapper uiConfigurationMapper) {
        this.uiConfigurationMapper = uiConfigurationMapper;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response get(@QueryParam("name") String name) {
        Map<String, String> applicationConfigurations = new HashMap<>();
        if(!Strings.isNullOrEmpty(name)) {
            UIConfigurationEntry entry = uiConfigurationMapper.selectSingleConfigurationNamedEntry(name);
            if(entry != null) {
                applicationConfigurations.put(entry.getName(), entry.getValue());
            }
        }else {
            // convert list of entry to map
            applicationConfigurations = uiConfigurationMapper.selectAll().stream()
                    .collect(Collectors.toMap(UIConfigurationEntry::getName, UIConfigurationEntry::getValue));
        }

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

    @GET
    @Path("/carrierconnections-v2-config")
    @Produces(MediaType.APPLICATION_JSON)
    public Response carrierConnectionsV2Config() {
        UIConfigurationEntry configurationEntry = Optional.ofNullable(uiConfigurationMapper.selectSingleConfigurationNamedEntry(CARRIER_CONNECTIONS_V2_ENABLED))
                .orElse(UIConfigurationEntry.builder().name(CARRIER_CONNECTIONS_V2_ENABLED).value("false").build());

        Map<String, String> applicationConfigurations = new HashMap<String, String>() {{
            put(configurationEntry.getName(), configurationEntry.getValue());
        }};
        return Response.status(Response.Status.OK).entity(applicationConfigurations).build();
    }


}
