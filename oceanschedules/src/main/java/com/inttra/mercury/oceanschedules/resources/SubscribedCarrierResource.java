package com.inttra.mercury.oceanschedules.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import java.util.*;
import java.util.stream.Collectors;
import javax.annotation.security.RolesAllowed;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;

/**
 * Produces a list of carriers who provided an external OS API
 *
 * @swaggerNotes 'implicitParam' notation - name|dataType|paramType|required|defaultValue|minValue|maxValue|allowableValues|allowMultiple|description
 * 'responseMessage' notation - statusCode message `object
 */
@Path("/apicarriers")
@Slf4j
public class SubscribedCarrierResource {

    private final ServiceLocator serviceLocator;
    private final NetworkParticipantClient networkParticipantClient;

    @Inject
    public SubscribedCarrierResource(ServiceLocator serviceLocator,
            NetworkParticipantClient networkParticipantClient) {
        this.serviceLocator = serviceLocator;
        this.networkParticipantClient = networkParticipantClient;
    }

    /**
     * Retrieve a list of subscribed carrier information
     *
     * @authorization required
     * @scope OCEANSCHEDULE_USER
     * @responseMessage 200 List of carrier data resources returned
     * @responseType java.util.List<com.inttra.mercury.oceanschedules.rto.CarrierData>
     * @responseMessage 400 Invalid parameters passed `com.inttra.mercury.oceanschedules.exception.OSExceptionResponse
     * @responseMessage 401 User is unauthorized `com.inttra.mercury.oceanschedules.exception.OSExceptionResponse
     * @responseMessage 403 User is forbidden `com.inttra.mercury.oceanschedules.exception.OSExceptionResponse
     * @responseMessage 500 An error has occurred `com.inttra.mercury.oceanschedules.exception.OSExceptionResponse
     */
    @GET
    @RolesAllowed({"OCEANSCHEDULE_USER"})
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public Response get() {
        // Ensure expected objects are not null
        if (serviceLocator == null || networkParticipantClient == null) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_CREATE_EXCEPTION);
        }

        // Get "subscribed carrier" (carriers with external API)
        Map<String, ServiceDiscoveryConfig> subscribedCarriers = serviceLocator.
                buildSubscribedCarrierResourceMap();
        if (subscribedCarriers == null) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.API_REQUEST_CONFIGURATOR_NOT_AVAILABLE);
        }

        // Get Carrier ID from "subscribed carrier"
        Set<String> carrierIds = subscribedCarriers.keySet();
        if (carrierIds == null) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.API_REQUEST_CONFIGURATOR_NOT_AVAILABLE);
        }

        // Get ALL carriers from network services
        List<CarrierData> carrierDataList = networkParticipantClient.getAllCarrierData();
        if (carrierDataList == null) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.NO_CARRIER_DATA_FOUND);
        }

        // Return list of subscribed carriers. May need to reduce this to be list of SCAC codes
        carrierDataList = carrierDataList
                .stream()
                .filter((CarrierData carrier) -> carrierIds.contains(carrier.getCarrierId()))
                .collect(Collectors.toList());

        return Response.status(Response.Status.OK).entity(carrierDataList).build();
    }

}
