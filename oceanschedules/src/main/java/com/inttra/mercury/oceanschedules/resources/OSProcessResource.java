package com.inttra.mercury.oceanschedules.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.service.OSProcessService;
import com.inttra.mercury.oceanschedules.util.sns.model.MetaData;
import lombok.extern.slf4j.Slf4j;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.core.UriInfo;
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
    public OSProcessResource(OSProcessService osProcessService) {
        this.osProcessService = osProcessService;
    }

    /**
     * Start OS Staging Process for one or more carriers (SCAC Codes)
     * <p>
     * <li>- When no query parameters are provided, then start OS Staging Process for all carriers</li>
     * <li>- When 'scacs; query parameter is provided, then start OS Staging Process for list of carriers</li>
     * <li>'scacs; query parameter should be a comma separated list of SCAC Codes</li>
     * <p>
     * Will return a 200 response with a list of maps.
     * Each map will have a SCAC code, the status of submitted SNS message and the time it was submitted
     * <p>
     * If unknown query parameter is entered, a 400 response code is returned
     *
     * @param sc
     * @param uriInfo
     * @return List<Map> - List of SCAC codes showing the status of submitted SNS message and the time it was submitted
     */
    @POST
    @Path("/staging/start")
    @RolesAllowed({"OCEANSCHEDULE_ADMIN_USER", "NETWORK_ADMIN"})
    @Timed
    public Response startStaging(@Context SecurityContext sc, @Context UriInfo uriInfo) {
        List<Map> result;
        Response.StatusType returnStatus;
        List<String> scacs = getScacCodes(uriInfo);
        if (scacs == null) {
            returnStatus = Response.Status.BAD_REQUEST;
            result = ImmutableList.of(ImmutableMap.of("ERROR", "Invalid input. Can only provide 'scacs' query parameter"));
        } else {
            returnStatus = Response.Status.OK;
            result = osProcessService.startStaging(scacs);
        }
        return Response.status(returnStatus).entity(result).build();
    }

    /**
     * Start OS Loader Process for one or more carriers (SCAC Codes)
     * Request can accept either a single Metadata object in the body of the request OR
     * 'scacs' query parameter (comma separated list of values)
     * <p>
     * <li>- When 'scacs; query parameter is provided, then start OS Loader Process for list of carriers</li>
     * <li>'scacs; query parameter should be a comma separated list of SCAC Codes</li>
     * <li>- When Metadata object is provided, then start OS Loader Process for the carrier in the Metadata objects</li>
     * <p>
     * Will return a 200 response with a list of maps.
     * Each map will have a SCAC code, the status of submitted SNS message and the time it was submitted
     * <p>
     * If unknown query parameter is entered, a 400 response code is returned
     * If both Metadata object and 'scacs' query parameter are provided, a 400 response code is returned
     *
     * @param sc
     * @param uriInfo
     * @return List<Map> - List of SCAC codes showing the status of submitted SNS message and the time it was submitted
     */
    @POST
    @Path("/loader/start")
    @Consumes(MediaType.APPLICATION_JSON)
    @RolesAllowed({"OCEANSCHEDULE_ADMIN_USER", "NETWORK_ADMIN"})
    @Timed
    public Response startLoader(@Context SecurityContext sc, @Context UriInfo uriInfo, MetaData metaData) {
        List<Map> result;
        Response.StatusType returnStatus;
        List<String> scacs = getScacCodes(uriInfo);

        // scacs == null: ERROR - User sent query parameter which was not 'scacs'
        // metadata == null & scacs == 0:  ERROR - User sent no data
        // metadata == null & scacs > 0: Valid - User sent one or more scac codes
        // metadata != null & scacs > 0: ERROR - User sent both scacs and metadata
        // metadata != null & scacs == 0: Valid - User sent metadata
        if (scacs == null) {
            returnStatus = Response.Status.BAD_REQUEST;
            result = ImmutableList.of(ImmutableMap.of("ERROR", "Invalid input. Can only provide 'scacs' query parameter"));
        } else if (metaData == null) {
            if (scacs.size() == 0) {
                returnStatus = Response.Status.BAD_REQUEST;
                result = ImmutableList.of(ImmutableMap.of("ERROR", "Missing input. Must provide metadata object in body or at least one value in 'scacs' query parameter."));
            } else {
                returnStatus = Response.Status.OK;
                result = osProcessService.startLoader(scacs);
            }
        } else {
            if (scacs.size() > 0) {
                returnStatus = Response.Status.BAD_REQUEST;
                result = ImmutableList.of(ImmutableMap.of("ERROR", "Invalid input. Can only provide metadata object in body or at least one value in 'scacs' query parameter."));
            } else {
                returnStatus = Response.Status.OK;
                result = osProcessService.startLoader(metaData);
            }
        }
        return Response.status(returnStatus).entity(result).build();
    }

    /**
     * Start OS Outbound Process for one or more carriers (SCAC Codes)
     * Request can accept either a single Metadata object in the body of the request OR
     * 'scacs' query parameter (comma separated list of values)
     * <p>
     * <li>- When 'scacs; query parameter is provided, then start OS Outbound Process for list of carriers</li>
     * <li>'scacs; query parameter should be a comma separated list of SCAC Codes</li>
     * <li>- When Metadata object is provided, then start OS Outbound Process for the carrier in the Metadata objects</li>
     * <p>
     * Will return a 200 response with a list of maps.
     * Each map will have a SCAC code, the status of submitted SNS message and the time it was submitted
     * <p>
     * If unknown query parameter is entered, a 400 response code is returned
     * If both Metadata object and 'scacs' query parameter are provided, a 400 response code is returned
     *
     * @param sc
     * @param uriInfo
     * @return List<Map> - List of SCAC codes showing the status of submitted SNS message and the time it was submitted
     */
    @POST
    @Path("/outbound/start")
    @Consumes(MediaType.APPLICATION_JSON)
    @RolesAllowed({"OCEANSCHEDULE_ADMIN_USER", "NETWORK_ADMIN"})
    @Timed
    public Response startOutbound(@Context SecurityContext sc, @Context UriInfo uriInfo, MetaData metaData) {
        List<Map> result;
        Response.StatusType returnStatus;
        List<String> scacs = getScacCodes(uriInfo);
        String inttraCompanyIds = getInttraCompanyIds(uriInfo);
        // scacs == null: ERROR - User sent query parameter which was not 'scacs'
        // metadata == null & scacs == 0:  ERROR - User sent no data
        // metadata == null & scacs > 0: Valid - User sent one or more scac codes
        // metadata != null & scacs > 0: ERROR - User sent both scacs and metadata
        // metadata != null & scacs == 0: Valid - User sent metadata
        if (scacs == null) {
            returnStatus = Response.Status.BAD_REQUEST;
            result = ImmutableList.of(ImmutableMap.of("ERROR", "Invalid input. Can only provide 'scacs' query parameter"));
        } else if (metaData == null) {
            if (scacs.size() == 0) {
                returnStatus = Response.Status.BAD_REQUEST;
                result = ImmutableList.of(ImmutableMap.of("ERROR", "Missing input. Must provide metadata object in body or at least one value in 'scacs' query parameter."));
            } else {
                returnStatus = Response.Status.OK;
                if (inttraCompanyIds != null) {
                    result = osProcessService.startOutbound(scacs, inttraCompanyIds);
                } else {
                    result = osProcessService.startOutbound(scacs);
                }
            }
        } else {
            if (scacs.size() > 0) {
                returnStatus = Response.Status.BAD_REQUEST;
                result = ImmutableList.of(ImmutableMap.of("ERROR", "Invalid input. Can only provide metadata object in body or at least one value in 'scacs' query parameter."));
            } else {
                returnStatus = Response.Status.OK;
                result = osProcessService.startOutbound(metaData);
            }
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

    private List<String> getScacCodes(UriInfo uriInfo) {
        if (uriInfo == null ||
                uriInfo.getQueryParameters() == null ||
                uriInfo.getQueryParameters().isEmpty()) {
            return new ArrayList<>();
        }
        if (!uriInfo.getQueryParameters().containsKey("scacs")) {
            return null;
        }
        String scacCodes = uriInfo.getQueryParameters().getFirst("scacs");
        if (Strings.isNullOrEmpty(scacCodes)) {
            return new ArrayList<>();
        }
        return Arrays.asList(scacCodes.split(","));
    }

    private String getInttraCompanyIds(UriInfo uriInfo) {
        if (uriInfo == null ||
                uriInfo.getQueryParameters() == null ||
                uriInfo.getQueryParameters().isEmpty()) {
            return null;
        }
        String inttraCompanyIds = uriInfo.getQueryParameters().getFirst("inttraCompanyIds");
        if (Strings.isNullOrEmpty(inttraCompanyIds)) {
            return null;
        }
        return inttraCompanyIds;
    }


    @POST
    @Path("/aggregator/start")
    @RolesAllowed({"OCEANSCHEDULE_ADMIN_USER", "NETWORK_ADMIN"})
    @Timed
    public Response startAggregator(@Context SecurityContext sc, @Context UriInfo uriInfo,MetaData metaData) {
        List<Map> result;
        Response.StatusType returnStatus;
        List<String> scacs = getScacCodes(uriInfo);

        // scacs == null: ERROR - User sent query parameter which was not 'scacs'
        // metadata == null & scacs == 0:  ERROR - User sent no data
        // metadata == null & scacs > 0: Valid - User sent one or more scac codes
        // metadata != null & scacs > 0: ERROR - User sent both scacs and metadata
        // metadata != null & scacs == 0: Valid - User sent metadata
        if (scacs == null) {
            returnStatus = Response.Status.BAD_REQUEST;
            result = ImmutableList.of(ImmutableMap.of("ERROR", "Invalid input. Can only provide 'scacs' query parameter"));
        } else if (metaData == null) {
            if (scacs.size() == 0) {
                returnStatus = Response.Status.BAD_REQUEST;
                result = ImmutableList.of(ImmutableMap.of("ERROR", "Missing input. Must provide metadata object in body or at least one value in 'scacs' query parameter."));
            } else {
                returnStatus = Response.Status.OK;
                result = osProcessService.startAggregator(scacs);
            }
        } else {
            if (scacs.size() > 0) {
                returnStatus = Response.Status.BAD_REQUEST;
                result = ImmutableList.of(ImmutableMap.of("ERROR", "Invalid input. Can only provide metadata object in body or at least one value in 'scacs' query parameter."));
            } else {
                returnStatus = Response.Status.OK;
                result = osProcessService.startAggregator(metaData);
            }
        }
        return Response.status(returnStatus).entity(result).build();
    }

}
