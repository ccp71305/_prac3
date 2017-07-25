package com.inttra.mercury.oceanschedules.resources;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.domain.UIConfigurationEntry;
import com.inttra.mercury.oceanschedules.persistence.mapper.aurora.UIConfigurationMapper;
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

    private UIConfigurationMapper UIConfigurationMapper;

    @Inject
    public UIConfigurationResource(UIConfigurationMapper UIConfigurationMapper) {
        this.UIConfigurationMapper = UIConfigurationMapper;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response get() {
        Map<String, String> applicationConfigurations = UIConfigurationMapper.select().stream()
            .collect(Collectors.toMap(UIConfigurationEntry::getName, UIConfigurationEntry::getValue));
        return Response.status(Response.Status.OK).entity(applicationConfigurations).build();
    }

}
