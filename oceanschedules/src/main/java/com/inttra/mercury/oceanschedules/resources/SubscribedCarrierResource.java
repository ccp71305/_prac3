package com.inttra.mercury.oceanschedules.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierData;
import com.inttra.mercury.oceanschedules.service.CarrierService;
import lombok.extern.slf4j.Slf4j;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Produces a list of carriers who provided an external OS API
 *
 * @swaggerNotes 'implicitParam' notation - name|dataType|paramType|required|defaultValue|minValue|maxValue|allowableValues|allowMultiple|description
 * 'responseMessage' notation - statusCode message `object
 */
@Path("/apicarriers")
@Slf4j
public class SubscribedCarrierResource {

    private static final String API = "API";
    private final CarrierService carrierService;

    @Inject
    public SubscribedCarrierResource(CarrierService carrierService) {
        this.carrierService = carrierService;
    }

    /**
     * Retrieve a list of subscribed carrier information
     *
     * @authorization required
     * @scope OCEANSCHEDULE_USER
     * @responseMessage 200 List of carrier data resources returned
     * @responseType java.util.List<com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierData>
     * @responseMessage 400 Invalid parameters passed `com.inttra.mercury.oceanschedules.exception.OSExceptionResponse
     * @responseMessage 401 User is unauthorized `com.inttra.mercury.oceanschedules.exception.OSExceptionResponse
     * @responseMessage 403 User is forbidden `com.inttra.mercury.oceanschedules.exception.OSExceptionResponse
     * @responseMessage 500 An error has occurred `com.inttra.mercury.oceanschedules.exception.OSExceptionResponse
     */
    @GET
    @RolesAllowed({"OCEANSCHEDULE_USER", "NETWORK_ADMIN"})
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public Response get() {
        List<CarrierData> apiCarriers = carrierService.getCarriers()
                .stream()
                .filter(carrierData -> carrierData.getOsDataSourceType().contains(API))
                .collect(Collectors.toList());
        return Response.status(Response.Status.OK).entity(apiCarriers).build();
    }

}
