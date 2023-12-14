package com.inttra.mercury.carrierservice.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.collect.ImmutableSet;
import com.google.inject.Singleton;
import com.inttra.mercury.carrierservice.PortsFilter;
import com.inttra.mercury.carrierservice.model.CarrierService;
import com.inttra.mercury.geography.model.Continent;
import com.inttra.mercury.carrierservice.model.ServicePort;
import com.inttra.mercury.carrierservice.model.TradeLane;
import com.inttra.mercury.carrierservice.persistence.CarrierServiceDao;
import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.persistence.GeographyDao;
import org.apache.commons.lang3.StringUtils;

import jakarta.inject.Inject;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Singleton
@Path("/carrier/service")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CarrierServiceResource {
    private final CarrierServiceDao carrierServiceDao;
    private final GeographyDao geographyDao;

    @Inject
    public CarrierServiceResource(CarrierServiceDao carrierServiceDao, GeographyDao geographyDao) {
        this.carrierServiceDao = carrierServiceDao;
        this.geographyDao = geographyDao;
    }

    /**
     * @param loadLocationId       - Location Id of sea port of load
     * @param dischargeLocationId  - Location Id of sea port of discharge
     * @param carrierParticipantId - participant id of a carrier
     * @return list of carrier services without ports list
     */
    @GET
    @Timed
    public List<CarrierService> getServices(@QueryParam("load") Integer loadLocationId,
                                            @QueryParam("discharge") Integer dischargeLocationId,
                                            @NotNull @QueryParam("participantid") Integer carrierParticipantId,
                                            @Pattern(regexp = TradeLane.TRADELANE_OR_EMPTY,
                                                    message = TradeLane.VALIDATION_MESSAGE)
                                            @QueryParam("tradelane") String tradeLane,
                                            @QueryParam("name") String serviceName) {
        validateGetServicesParameters(loadLocationId, dischargeLocationId, tradeLane, serviceName);

        if (StringUtils.isNotBlank(tradeLane)) {
            return carrierServiceDao.getCarrierServicesByTradeLane(carrierParticipantId,
                    TradeLane.getOrigin(tradeLane), TradeLane.getDestination(tradeLane));
        } else if (StringUtils.isNotBlank(serviceName)) {
            return carrierServiceDao.getCarrierServicesByName(carrierParticipantId, serviceName);
        } else if (loadLocationId != null && dischargeLocationId != null) {
            Set<Integer> loadLocationIds = extendWithPortsOfEquivalence(loadLocationId);
            Set<Integer> dischargeLocationIds = extendWithPortsOfEquivalence(dischargeLocationId);
            return carrierServiceDao.getCarrierServicesByPorts(loadLocationIds, dischargeLocationIds, carrierParticipantId);
        } else {
            return carrierServiceDao.getCarrierServices(carrierParticipantId);
        }
    }

    private Set<Integer> extendWithPortsOfEquivalence(Integer locationId) {
        Optional<Geography> getById = geographyDao.getById(locationId);
        if (getById.isPresent()) {
            Geography geography = getById.get();
            if (geography.getPortsOfEquivalence() != null) {
                Set<Integer> portsOfEqIds = geography.getPortsOfEquivalence().stream()
                        .map(Geography::getLocationId)
                        .collect(Collectors.toSet());
                return ImmutableSet.<Integer>builder()
                        .add(locationId)
                        .addAll(portsOfEqIds)
                        .build();
            }
        }
        return ImmutableSet.of(locationId);
    }

    private void validateGetServicesParameters(Integer loadLocationId, Integer dischargeLocationId, String tradeLane, String serviceName) {
        if (StringUtils.isNotBlank(tradeLane) && !(StringUtils.isBlank(serviceName) && loadLocationId == null && dischargeLocationId == null)) {
            throw new WebApplicationException("tradelane cannot be used with name, load, discharge", Response.Status.BAD_REQUEST);
        }

        if (StringUtils.isNotBlank(serviceName) && !(StringUtils.isBlank(tradeLane) && loadLocationId == null && dischargeLocationId == null)) {
            throw new WebApplicationException("name cannot be used with tradelane, load, discharge", Response.Status.BAD_REQUEST);
        }

        if ((loadLocationId != null || dischargeLocationId != null) && !(StringUtils.isBlank(serviceName) && StringUtils.isBlank(tradeLane))) {
            throw new WebApplicationException("load, discharge cannot be used with tradelane, name", Response.Status.BAD_REQUEST);
        }

        if (loadLocationId != null && dischargeLocationId == null) {
            throw new WebApplicationException("load cannot be used without discharge", Response.Status.BAD_REQUEST);
        }

        if (loadLocationId == null && dischargeLocationId != null) {
            throw new WebApplicationException("discharge cannot be used without load", Response.Status.BAD_REQUEST);
        }
    }

    /**
     * @param serviceId - unique id of carrier service
     * @return single service with ports list
     */
    @GET
    @Timed
    @Path("/{serviceId}")
    public Optional<CarrierService> getServiceById(@PathParam("serviceId") int serviceId) {
        return Optional.ofNullable(carrierServiceDao.getCarrierServiceById(serviceId));
    }

    /**
     * @param serviceId              - unique id of carrier service
     * @param portsOfLoadByTradeLane - trade-lane, if set then ports of origin are returned only
     * @return ports list of the service
     */
    @GET
    @Timed
    @Path("/{serviceId}/ports")
    public List<ServicePort> getServicePorts(@PathParam("serviceId") int serviceId,
                                             @Pattern(regexp = TradeLane.TRADELANE_OR_EMPTY,
                                                     message = TradeLane.VALIDATION_MESSAGE)
                                             @QueryParam("polByTradeLane") String portsOfLoadByTradeLane) {
        Optional<CarrierService> serviceById = Optional.ofNullable(carrierServiceDao.getCarrierServiceById(serviceId));

        if (serviceById.isPresent()) {
            final CarrierService service = serviceById.get();

            if (StringUtils.isNotBlank(portsOfLoadByTradeLane)) {
                final Continent origin = TradeLane.getOrigin(portsOfLoadByTradeLane);
                final Continent destination = TradeLane.getDestination(portsOfLoadByTradeLane);
                final PortsFilter portsFilter = new PortsFilter(service.getPorts());
                return portsFilter.getPortsOfOrigin(origin, destination);
            }
            return service.getPorts();
        }
        return Collections.emptyList();
    }
}
