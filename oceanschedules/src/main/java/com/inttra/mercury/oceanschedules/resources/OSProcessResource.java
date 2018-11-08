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
import javax.ws.rs.core.UriInfo;
import java.util.ArrayList;
import java.util.Arrays;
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

    /**
     * Start OS Staging Process for one or more carriers (SCAC Codes)
     * <p>
     *
     * @param sc
     * @param uriInfo
     * @authorization required
     * @scope OCEANSCHEDULE_ADMIN_USER
     * @scope NETWORK_ADMIN
     * @implicitParam scacs|String|query|false|||||false|one or more carrier SCAC code
     * @responseMessage 200 Successful response returning a list of maps, detailing results of SNS submission
     * @responseType java.util.List<java.util.Map>
     */
    @POST
    @Path("/staging/start")
    @RolesAllowed({"OCEANSCHEDULE_ADMIN_USER", "NETWORK_ADMIN"})
    @Timed
    public Response startStaging(@Context SecurityContext sc, @Context UriInfo uriInfo) {
        List<String> scacs = new ArrayList<>();
        if (uriInfo != null && uriInfo.getQueryParameters().containsKey("scacs")) {
            String scacCodes = uriInfo.getQueryParameters().getFirst("scacs");
            if (!Strings.isNullOrEmpty(scacCodes)) {
                scacs = Arrays.asList(scacCodes.split(","));
            }
        }
        List<Map> result = osProcessService.startStaging(scacs);
        return Response.status(Response.Status.OK).entity(result).build();
    }

    //TODO: Delete from DLQ is matching scac is found
    /**
     * Start OS Loader Process for one or more carriers (SCAC Codes)
     * @param sc
     * @param uriInfo
     * @authorization required
     * @scope OCEANSCHEDULE_ADMIN_USER
     * @scope NETWORK_ADMIN
     * @implicitParam scacs|String|query|false|||||false|one or more carrier SCAC code
     * @body
     * @responseMessage 200 Successful response returning a list of maps, detailing results of SNS submission
     * @responseType java.util.List<java.util.Map>
     */
    @POST
    @Path("/loader/start")
    @Consumes(MediaType.APPLICATION_JSON)
    @RolesAllowed({"OCEANSCHEDULE_ADMIN_USER", "NETWORK_ADMIN"})
    @Timed
    public Response startLoader(@Context SecurityContext sc, @Context UriInfo uriInfo, MetaData metaData) {
        List<Map> result;
        Response.StatusType returnStatus;
        List<String> scacs = new ArrayList<>();
        if (uriInfo != null && uriInfo.getQueryParameters().containsKey("scacs")) {
            String scacCodes = uriInfo.getQueryParameters().getFirst("scacs");
            if (!Strings.isNullOrEmpty(scacCodes)) {
                scacs = Arrays.asList(scacCodes.split(","));
            }
        }

        if (metaData == null) {
            if (scacs.isEmpty()) {
                returnStatus = Response.Status.BAD_REQUEST;
                result = ImmutableList.of(ImmutableMap.of("ERROR", "Missing input. Must provide metadata object in body or comma separated list of SCAC code(s) as query parameter"));
            } else {
                returnStatus = Response.Status.OK;
                result = osProcessService.startLoader(scacs);
            }
        } else if (scacs.size() > 0) {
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
    public Response purge(@Context SecurityContext sc, @QueryParam("scac") String scac) {
        if (Strings.isNullOrEmpty(scac)) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Missing SCAC code").build();
        }
        List<Map> result = osProcessService.purgeData(scac);
        return Response.status(Response.Status.OK).entity(result).build();
    }
}
