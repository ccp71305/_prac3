package com.inttra.mercury.oceanschedules.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierData;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import com.inttra.mercury.oceanschedules.service.CarrierService;
import lombok.extern.slf4j.Slf4j;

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
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.List;
import java.util.Optional;

@Path("/carrier")
@Slf4j
public class CarrierResource {

    public static final String NO_PORT_PAIRS_FOUND_FOR_THE_GIVEN_ID = "No Port pairs found for the given id";
    private final CarrierService carrierService;

    @Inject
    public CarrierResource(CarrierService carrierService) {
        this.carrierService = carrierService;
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
        try {
            if (Strings.isNullOrEmpty(scac) && Strings.isNullOrEmpty(loadPortUnCode) && Strings.isNullOrEmpty(destinationPortUnCode)
                && (null == supportedByCarrier)) {
                return carrierService.getAllCarrierPortPairs();
            } else {
                if (null == supportedByCarrier) {
                    supportedByCarrier = true; // By default supportedByCarrier is true
                }
                PortPair portPair = PortPair.builder().scac(scac).loadPortUnCode(loadPortUnCode).destinationPortUnCode(destinationPortUnCode)
                        .supportedByCarrier(supportedByCarrier).build();
                return carrierService.getPortPairs(portPair);
            }
        } catch (Exception e) {
            log.error("Error occurred while fetching the port pairs for the given search params", e);
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);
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
            throw new NotFoundException(NO_PORT_PAIRS_FOUND_FOR_THE_GIVEN_ID);
        }
    }


    @POST
    @Path("/port-pair")
    @RolesAllowed({"OCEANSCHEDULE_API_USER", "OCEANSCHEDULE_USER"})
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public Response addPortPair(@Context SecurityContext securityContext,
                                          @NotNull PortPair portPair) {
        try {
            InttraPrincipal user = (InttraPrincipal) securityContext.getUserPrincipal();
            carrierService.addPortPair(portPair, user.getId());
            return Response.status(Response.Status.CREATED).build();
        } catch (Exception e) {
            log.error("Error occurred while creating the port pairs", e);
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_CREATE_EXCEPTION);
        }
    }


    @PUT
    @Path("/port-pair/{id}/{supportedByCarrier}")
    @RolesAllowed({"OCEANSCHEDULE_API_USER", "OCEANSCHEDULE_USER"})
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public Response updatePortPair(@Context SecurityContext securityContext,
                                             @PathParam("id") Integer id,
                                             @PathParam("supportedByCarrier") boolean supportedByCarrier) {
        try {
            InttraPrincipal user = (InttraPrincipal) securityContext.getUserPrincipal();
            Optional<PortPair> portPair = carrierService.getCarrierPortPairById(id);
            if (portPair.isPresent()) {
               carrierService.updatePortPair(portPair.get(), supportedByCarrier, user.getId());
               return Response.status(Response.Status.ACCEPTED).build();
            } else {
                throw new NotFoundException(NO_PORT_PAIRS_FOUND_FOR_THE_GIVEN_ID);
            }
        } catch (NotFoundException e) {
            log.error(NO_PORT_PAIRS_FOUND_FOR_THE_GIVEN_ID);
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.NO_CARRIER_DATA_FOUND);
        } catch (Exception e) {
            log.error("Error occurred while updating the port pairs", e);
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_UPDATE_EXCEPTION);
        }
    }


    @DELETE
    @Path("/port-pair/{id}")
    @RolesAllowed({"OCEANSCHEDULE_API_USER", "OCEANSCHEDULE_USER"})
    @Timed
    public Response deletePortPair(@PathParam("id") Integer id) {
        try {
            Optional<PortPair> portPair = carrierService.getCarrierPortPairById(id);
            if (portPair.isPresent()) {
                carrierService.deletePortPair(id);
                return Response.status(Response.Status.NO_CONTENT).build();
            } else {
                throw new NotFoundException(NO_PORT_PAIRS_FOUND_FOR_THE_GIVEN_ID);
            }
        } catch (NotFoundException e) {
            log.error(NO_PORT_PAIRS_FOUND_FOR_THE_GIVEN_ID);
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.NO_CARRIER_DATA_FOUND);
        } catch (Exception e) {
            log.error("Error occurred while deleting the port pairs by its id", e);
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_DELETE_EXCEPTION);
        }
    }
}
