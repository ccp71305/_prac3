package com.inttra.mercury.oceanschedules.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierData;
import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import com.inttra.mercury.oceanschedules.service.CarrierService;
import lombok.extern.slf4j.Slf4j;

import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import java.util.List;

@Path("/carrier")
@Slf4j
public class CarrierResource {

    public static final String NO_PORT_PAIRS_FOUND_FOR_THE_GIVEN_ID = "No Port pairs found for the given id";
    public static final String ERROR_OCCURRED_WHILE_UPDATING_THE_PORT_PAIRS = "Error occurred while updating the port pairs";
    public static final String ERROR_OCCURRED_WHILE_CREATING_THE_PORT_PAIRS = "Error occurred while creating the port pairs";
    public static final String EMPTY_OR_NULL_NOT_ALLOWED = "Null or Empty value not allowed for scac, loadPortUnCode and destinationPortUnCode";
    public static final String DUPLICATE_ENTRY_FOR_SCAC_LOADPORTUNCODE_AND_DESTINATIONPORTUNCODE_COMBINATION = "Duplicate entry for scac, loadPortUnCode and destinationPortUnCode combination";


    private final CarrierService carrierService;


    @Inject
    public CarrierResource(CarrierService carrierService) {
        this.carrierService = carrierService;
    }


    @GET
    @RolesAllowed({"OCEANSCHEDULE_API_USER", "OCEANSCHEDULE_USER", "NETWORK_ADMIN"})
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public Response get() {
        List<CarrierData> carrierDataList = carrierService.getCarriers();
        return Response.status(Response.Status.OK).entity(carrierDataList).build();
    }


    @GET
    @Path("/port-pair")
    @RolesAllowed({"OCEANSCHEDULE_API_USER", "OCEANSCHEDULE_USER", "NETWORK_ADMIN"})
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
    @RolesAllowed({"OCEANSCHEDULE_API_USER", "OCEANSCHEDULE_USER", "NETWORK_ADMIN"})
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public PortPair getCarrierPortPairById(@PathParam("id") Integer id) {
        return carrierService.getCarrierPortPairById(id);
    }


    @POST
    @Path("/port-pair")
    @RolesAllowed({"OCEANSCHEDULE_API_USER", "OCEANSCHEDULE_USER", "NETWORK_ADMIN"})
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public PortPair addPortPair(@Context SecurityContext securityContext,
                                          @NotNull PortPair portPair) {
        InttraPrincipal user = (InttraPrincipal) securityContext.getUserPrincipal();
        return carrierService.addPortPair(portPair, user.getId());
    }


    @PUT
    @Path("/port-pair/{id}/{supportedByCarrier}")
    @RolesAllowed({"OCEANSCHEDULE_API_USER", "OCEANSCHEDULE_USER", "NETWORK_ADMIN"})
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public PortPair updatePortPair(@Context SecurityContext securityContext,
                                             @PathParam("id") Integer id,
                                             @PathParam("supportedByCarrier") boolean supportedByCarrier) {
        InttraPrincipal user = (InttraPrincipal) securityContext.getUserPrincipal();
        return carrierService.updateSupportedByCarrier(id, supportedByCarrier, user.getId());
    }

    @PUT
    @Path("/port-pair/{id}/refreshRequestPayload")
    @RolesAllowed({"OCEANSCHEDULE_API_USER", "OCEANSCHEDULE_USER", "NETWORK_ADMIN"})
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public PortPair refreshRequestPayload(@Context SecurityContext securityContext,
                                   @PathParam("id") Integer id) {
        InttraPrincipal user = (InttraPrincipal) securityContext.getUserPrincipal();
        return carrierService.refreshRequestPayload(id, user.getId());
    }

    @DELETE
    @Path("/port-pair/{id}")
    @RolesAllowed({"OCEANSCHEDULE_API_USER", "OCEANSCHEDULE_USER", "NETWORK_ADMIN"})
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public Response deletePortPair(@PathParam("id") Integer id) {
        if (carrierService.deletePortPair(id)) {
            return Response.status(Response.Status.NO_CONTENT).build();
        } else {
            throw new WebApplicationException(String.format("Failed to delete %s", id), Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

}
