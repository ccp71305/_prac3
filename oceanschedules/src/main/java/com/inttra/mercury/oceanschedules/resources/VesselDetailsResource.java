package com.inttra.mercury.oceanschedules.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.model.VesselDetails;
import com.inttra.mercury.oceanschedules.service.VesselDetailsService;
import lombok.extern.slf4j.Slf4j;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.io.IOException;
import java.util.Optional;

/**
 * @swaggerNotes 'implicitParam' notation - name|dataType|paramType|required|defaultValue|minValue|maxValue|allowableValues|allowMultiple|description
 * 'responseMessage' notation - statusCode message `object
 */
@Singleton
@Path("/vesseldetails")
@Slf4j
public class VesselDetailsResource {

    private VesselDetailsService vesselDetailsService;

    @Inject
    public VesselDetailsResource(VesselDetailsService vesselDetailsService) {
        this.vesselDetailsService = vesselDetailsService;
    }

    /**
     * Retrieve vessel information by providing a vessel's IMO number
     *
     * @authorization required
     * @scope OCEANSCHEDULE_USER
     * @implicitParam imoNumber|String|query|true|||||false|vessel imo number
     * @responseMessage 200 Vessel details returned
     * @responseType com.inttra.mercury.oceanschedules.model.VesselDetails
     * @responseMessage 400 Invalid parameters passed `com.inttra.mercury.oceanschedules.exception.OSExceptionResponse
     * @responseMessage 401 User is unauthorized `com.inttra.mercury.oceanschedules.exception.OSExceptionResponse
     * @responseMessage 403 User is forbidden `com.inttra.mercury.oceanschedules.exception.OSExceptionResponse
     * @responseMessage 500 An error has occurred `com.inttra.mercury.oceanschedules.exception.OSExceptionResponse
     */
    @GET
    @RolesAllowed({"OCEANSCHEDULE_USER", "NETWORK_ADMIN"})
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public Response get(@QueryParam("imoNumber") String imoNumber) {
        try {
            Optional<VesselDetails> vesselDetails = vesselDetailsService.getVesselDetails(imoNumber);
            if (vesselDetails.isPresent()) {
                return Response.status(Response.Status.OK).entity(vesselDetails.get()).build();
            }
            return Response.status(Response.Status.NO_CONTENT).build();
        } catch (IOException e) {
            log.error("Error happens when parsing json", e);
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);
        }
    }
}
