package com.inttra.mercury.oceanschedules.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.service.OSProcessService;
import com.inttra.mercury.oceanschedules.util.sns.model.MetaData;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.time.OffsetTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Path("/process-maintenance")
@Produces(MediaType.APPLICATION_JSON)
@Slf4j
public class OSProcessResource {
    private static final String SUCCESS = "Successfully submitted message to SNS";
    private static final String FAILURE = "Failed submission to SNS";
    private final OSProcessService osProcessService;

    @Inject
    public OSProcessResource(OSProcessService osProcessService){
        this.osProcessService = osProcessService;
    }

    @POST
    @Path("/staging/start")
    @RolesAllowed({"NETWORK_ADMIN"})
    @Timed
    public Response post(@Context SecurityContext sc, @QueryParam("scacs") List<String> scacs) {
        List<String> validScacCodes = osProcessService.validateOrGetScacCodes(scacs);
        List<Map<String, String>> result = validScacCodes.stream()
            .map(scac -> {
                try {
                    osProcessService.startStagingProcess(scac);
                    return ImmutableMap.of(scac, SUCCESS);
                } catch (Exception ex) {
                    log.error("Error while submitting staging message to SNS for carrier {}", scac);
                    return ImmutableMap.of(scac, FAILURE);
                }
            })
            .collect(Collectors.toList());
        return Response.status(Response.Status.OK).entity(result).build();
    }


}
