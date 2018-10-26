package com.inttra.mercury.oceanschedules.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.service.OSProcessService;
import com.inttra.mercury.oceanschedules.util.sns.model.MetaData;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.List;
import java.util.Map;

@Path("/process-maintenance")
@Produces(MediaType.APPLICATION_JSON)
@Slf4j
public class OSProcessResource {
    private final OSProcessService osProcessService;

    @Inject
    public OSProcessResource(OSProcessService osProcessService){
        this.osProcessService = osProcessService;
    }

    @POST
    @Path("/staging/start")
    @RolesAllowed({"OCEANSCHEDULE_ADMIN_USER", "NETWORK_ADMIN"})
    @Timed
    public Response startStaging(@Context SecurityContext sc, @QueryParam("scacs") List<String> scacs) {
        List<Map> result = osProcessService.startStaging(scacs);
        return Response.status(Response.Status.OK).entity(result).build();
    }

    //TODO: Delete from DLQ is matching scac is found
    @POST
    @Path("/loader/start")
    @Consumes(MediaType.APPLICATION_JSON)
    @RolesAllowed({"OCEANSCHEDULE_ADMIN_USER", "NETWORK_ADMIN"})
    @Timed
    public Response startLoader(@Context SecurityContext sc, MetaData metaData, @QueryParam("scac") String scac) {
        List<Map> result;
        Response.StatusType returnStatus;
        if (metaData == null) {
            if (Strings.isNullOrEmpty(scac)) {
                returnStatus = Response.Status.BAD_REQUEST;
                result = ImmutableList.of(ImmutableMap.of("ERROR", "Missing input. Must provide metadata object or SCAC code"));
            } else {
                returnStatus = Response.Status.OK;
                result = osProcessService.startLoader(scac);
            }
        } else if (scac != null && scac.trim().length() > 0) {
            returnStatus = Response.Status.BAD_REQUEST;
            result = ImmutableList.of(ImmutableMap.of("ERROR", "Invalid input. Can only provide Metadata object or SCAC code, not both"));
        } else {
            returnStatus = Response.Status.OK;
            result = osProcessService.startLoader(metaData);
        }
        return Response.status(returnStatus).entity(result).build();
    }

    //TODO: Delete from DLQ is matching scac is found
    @POST
    @Path("/outbound/start")
    @Consumes(MediaType.APPLICATION_JSON)
    @RolesAllowed({"OCEANSCHEDULE_ADMIN_USER", "NETWORK_ADMIN"})
    @Timed
    public Response startOutbound(@Context SecurityContext sc, MetaData metaData, @QueryParam("scac") String scac) {
        List<Map> result;
        Response.StatusType returnStatus;
        if (metaData == null) {
            if (Strings.isNullOrEmpty(scac)) {
                returnStatus = Response.Status.BAD_REQUEST;
                result = ImmutableList.of(ImmutableMap.of("ERROR", "Missing input. Must provide metadata object or SCAC code"));
            } else {
                returnStatus = Response.Status.OK;
                result = osProcessService.startOutbound(scac);
            }
        } else if (scac != null && scac.trim().length() > 0 ) {
            returnStatus = Response.Status.BAD_REQUEST;
            result = ImmutableList.of(ImmutableMap.of("ERROR", "Invalid input. Can only provide Metadata object or SCAC code, not both"));
        } else {
            returnStatus = Response.Status.OK;
            result = osProcessService.startOutbound(metaData);
        }
        return Response.status(returnStatus).entity(result).build();
    }

    @DELETE
    @Path("/purge")
    @Consumes(MediaType.APPLICATION_JSON)
    @RolesAllowed({"OCEANSCHEDULE_ADMIN_USER", "NETWORK_ADMIN"})
    @Timed
    public Response purge(@Context SecurityContext sc, @QueryParam("scacs") List<String> scacs) {
        if (scacs == null || scacs.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Missing SCAC code").build();
        }
        if (scacs.size() > 1) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Only one scac is allowed to be processed at a time").build();
        }
        List<Map> result = osProcessService.purgeData(scacs.get(0));
        return Response.status(Response.Status.OK).entity(result).build();
    }
}
