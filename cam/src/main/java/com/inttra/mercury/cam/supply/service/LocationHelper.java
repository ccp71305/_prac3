package com.inttra.mercury.cam.supply.service;

import com.google.common.collect.ImmutableSet;
import com.google.inject.Inject;
import com.inttra.mercury.cam.core.model.CarrierServicePort;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.LocationIdentifierAssociation;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.service.external.CachingCarrierServicePortsService;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;

import java.util.Set;
import java.util.stream.Collectors;

import static java.util.Collections.singleton;
import static java.util.stream.Collectors.toSet;

public class LocationHelper {

    private final CachingCarrierServicePortsService cachingCarrierServicePortsService;
    private final GeographyClient geographyClient;

    @Inject
    public LocationHelper(CachingCarrierServicePortsService cachingCarrierServicePortsService,
                          GeographyClient geographyClient) {
        this.cachingCarrierServicePortsService = cachingCarrierServicePortsService;
        this.geographyClient = geographyClient;
    }

    public Set<Integer> getPortOfLoadLocations(Supply supply) {
        Set<Integer> portsOfLoad;
        SupplyDetails details = supply.getDetails();

        SupplyBy supplyBy = supply.getDetails().getSupplyBy();
        if (supplyBy == SupplyBy.PORT) {
            portsOfLoad = singleton(supply.getPort().getLocationId());
        } else {
            portsOfLoad = cachingCarrierServicePortsService
                    .getPorts(details.getServiceId(), details.getTradeLane())
                    .stream()
                    .map(CarrierServicePort::getLocationId)
                    .collect(Collectors.toSet());
        }
        return portsOfLoad;
    }

    public Set<Integer> getPortOfLoadLocations(Forecast forecast) {
        Seaport portOfLoad = forecast.getDetails().getPortOfLoad();
        return concatWithAssociatedPortLocations(portOfLoad.getLocationId());
    }

    private Set<Integer> concatWithAssociatedPortLocations(Integer portLocationId) {
        Geography geography = geographyClient.getGeographyById(portLocationId)
                .orElseThrow(() -> new CannotFindPortException("Can't find port for given locationId: " + portLocationId));

        Set<Integer> associatedLocations = geography.getIdentifierAssociations().stream()
                .filter(LocationIdentifierAssociation::isActive)
                .map(LocationIdentifierAssociation::getLocationId).collect(toSet());

        return ImmutableSet.<Integer>builder()
                .add(portLocationId)
                .addAll(associatedLocations).build();
    }

    class CannotFindPortException extends RuntimeException {
        CannotFindPortException(String message) {
            super(message);
        }
    }
}
