package com.inttra.mercury.oceanschedules.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierData;
import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import com.inttra.mercury.oceanschedules.service.CarrierService;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.exceptions.PersistenceException;

import javax.annotation.security.RolesAllowed;
import javax.validation.constraints.NotNull;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.Optional;

@Path("/carrier")
@Slf4j
public class CarrierResource {

    public static final String NO_PORT_PAIRS_FOUND_FOR_THE_GIVEN_ID = "No Port pairs found for the given id";
    public static final String ERROR_OCCURRED_WHILE_UPDATING_THE_PORT_PAIRS = "Error occurred while updating the port pairs";
    public static final String ERROR_OCCURRED_WHILE_CREATING_THE_PORT_PAIRS = "Error occurred while creating the port pairs";
    public static final String EMPTY_OR_NULL_NOT_ALLOWED = "Null or Empty value not allowed for scac, loadPortUnCode and destinationPortUnCode";
    public static final String INVALID_SCAC_CODE_BAD_REQUEST = "Provided Scac code is invalid";
    public static final String INVALID_LOAD_AND_DESTINATION_PORT_CODE_BAD_REQUEST = "Provided LoadPortUnCode or DestinationPortUnCode is invalid";
    public static final String DUPLICATE_ENTRY_FOR_SCAC_LOADPORTUNCODE_AND_DESTINATIONPORTUNCODE_COMBINATION = "Duplicate entry for scac, loadPortUnCode and destinationPortUnCode combination";


    private final CarrierService carrierService;
    private final NetworkParticipantClient networkParticipantClient;
    private final GeographyClient geographyClient;


    @Inject
    public CarrierResource(CarrierService carrierService,
                           NetworkParticipantClient networkParticipantClient,
                           GeographyClient geographyClient) {
        this.carrierService = carrierService;
        this.networkParticipantClient = networkParticipantClient;
        this.geographyClient = geographyClient;
    }


    @GET
    @RolesAllowed({"OCEANSCHEDULE_API_USER", "OCEANSCHEDULE_USER"})
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public Response get() {
        List<CarrierData> carrierDataList = carrierService.getCarriers();
        return Response.status(Response.Status.OK).entity(carrierDataList).build();
    }


    @GET
    @Path("/port-pair")
    @RolesAllowed({"OCEANSCHEDULE_API_USER", "OCEANSCHEDULE_USER"})
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public List<PortPair> getPortPairs(@QueryParam("scac") String scac,
                                       @QueryParam("loadPortUnCode") String loadPortUnCode,
                                       @QueryParam("destinationPortUnCode") String destinationPortUnCode,
                                       @QueryParam("supportedByCarrier") Boolean supportedByCarrier) {
        if (Strings.isNullOrEmpty(scac) && Strings.isNullOrEmpty(loadPortUnCode) && Strings.isNullOrEmpty(destinationPortUnCode)
                && (supportedByCarrier == null)) {
            return carrierService.getAllCarrierPortPairs();
        } else {
            return carrierService.getPortPairs(scac, loadPortUnCode, destinationPortUnCode, supportedByCarrier);
        }
    }


    @GET
    @Path("/port-pair/{id}")
    @RolesAllowed({"OCEANSCHEDULE_API_USER", "OCEANSCHEDULE_USER"})
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public PortPair getCarrierPortPairById(@PathParam("id") Integer id) {
        Optional<PortPair> portPair = carrierService.getCarrierPortPairById(id);
        if (portPair.isPresent()) {
            return portPair.get();
        } else {
            log.error(NO_PORT_PAIRS_FOUND_FOR_THE_GIVEN_ID);
            throw new WebApplicationException(NO_PORT_PAIRS_FOUND_FOR_THE_GIVEN_ID, Response.Status.BAD_REQUEST);
        }
    }


    @POST
    @Path("/port-pair")
    @RolesAllowed({"OCEANSCHEDULE_API_USER", "OCEANSCHEDULE_USER"})
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public PortPair addPortPair(@Context SecurityContext securityContext,
                                          @NotNull PortPair portPair) {
        try {
            String scac = portPair.getScac();
            String loadPortUnCode = portPair.getLoadPortUnCode();
            String destinationPortUnCode = portPair.getDestinationPortUnCode();
            InttraPrincipal user = (InttraPrincipal) securityContext.getUserPrincipal();

            if (Strings.isNullOrEmpty(scac) || Strings.isNullOrEmpty(loadPortUnCode)
                    || Strings.isNullOrEmpty(destinationPortUnCode)) {
                throw new WebApplicationException(EMPTY_OR_NULL_NOT_ALLOWED, Response.Status.BAD_REQUEST);
            } else {
                portPair.setLoadPortUnCode(loadPortUnCode.toUpperCase());
                portPair.setDestinationPortUnCode(destinationPortUnCode.toUpperCase());

                validateScac(scac);
                validateUnLocCode(portPair.getLoadPortUnCode());
                validateUnLocCode(portPair.getDestinationPortUnCode());

                Optional<PortPair> portPairCreated = carrierService.addPortPair(portPair, user.getId());
                return portPairCreated.orElseThrow(() -> {
                    throw new WebApplicationException(ERROR_OCCURRED_WHILE_CREATING_THE_PORT_PAIRS, Response.Status.BAD_REQUEST);} );
            }
        } catch (PersistenceException e) {
            if (e.getCause() instanceof SQLIntegrityConstraintViolationException) {
                throw new WebApplicationException(DUPLICATE_ENTRY_FOR_SCAC_LOADPORTUNCODE_AND_DESTINATIONPORTUNCODE_COMBINATION, Response.Status.BAD_REQUEST);
            } else {
                throw new WebApplicationException(ERROR_OCCURRED_WHILE_CREATING_THE_PORT_PAIRS, Response.Status.INTERNAL_SERVER_ERROR);
            }
        }
    }


    @PUT
    @Path("/port-pair/{id}/{supportedByCarrier}")
    @RolesAllowed({"OCEANSCHEDULE_API_USER", "OCEANSCHEDULE_USER"})
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public PortPair updatePortPair(@Context SecurityContext securityContext,
                                             @PathParam("id") Integer id,
                                             @PathParam("supportedByCarrier") boolean supportedByCarrier) {
        InttraPrincipal user = (InttraPrincipal) securityContext.getUserPrincipal();
        Optional<PortPair> portPair = carrierService.getCarrierPortPairById(id);
        if (portPair.isPresent()) {
            Optional<PortPair> portPairUpdated = carrierService.updatePortPair(portPair.get(), supportedByCarrier, user.getId());
            if (portPairUpdated.isPresent()) {
                return portPairUpdated.get();
            } else {
                throw new WebApplicationException(ERROR_OCCURRED_WHILE_UPDATING_THE_PORT_PAIRS, Response.Status.BAD_REQUEST);
            }
        } else {
            throw new NotFoundException(NO_PORT_PAIRS_FOUND_FOR_THE_GIVEN_ID);
        }
    }


    @DELETE
    @Path("/port-pair/{id}")
    @RolesAllowed({"OCEANSCHEDULE_API_USER", "OCEANSCHEDULE_USER"})
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public Response deletePortPair(@PathParam("id") Integer id) {
        PortPair portPair = getCarrierPortPairById(id);
        if (portPair != null) {
            carrierService.deletePortPair(id);
            return Response.status(Response.Status.NO_CONTENT).build();
        } else {
            throw new NotFoundException(NO_PORT_PAIRS_FOUND_FOR_THE_GIVEN_ID);
        }
    }


    private void validateScac(String scac) {
        // networkParticipantClient.getCarrierDataByScacCode() takes care of converting scac to UpperCase
        CarrierData carrierData = networkParticipantClient.getCarrierDataByScacCode(scac);
        if (carrierData == null) {
            throw new WebApplicationException(INVALID_SCAC_CODE_BAD_REQUEST, Response.Status.BAD_REQUEST);
        }
    }


    private void validateUnLocCode(String unLocCode) {
       Optional<Geography> geography = geographyClient.getGeoLocationDataByCode(unLocCode);
       if (geography.isEmpty()) {
           throw new WebApplicationException(INVALID_LOAD_AND_DESTINATION_PORT_CODE_BAD_REQUEST, Response.Status.BAD_REQUEST);
       }
    }

}
