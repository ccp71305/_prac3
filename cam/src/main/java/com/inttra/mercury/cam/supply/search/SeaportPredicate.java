package com.inttra.mercury.cam.supply.search;

import com.inttra.mercury.cam.core.model.CarrierServicePort;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.service.external.CachingCarrierServicePortsService;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyDetails;

import java.util.List;
import java.util.function.Predicate;

public class SeaportPredicate implements Predicate<Supply> {
    private final CachingCarrierServicePortsService cachingServicePortsService;
    private final Integer portLocationId;
    private final boolean matchNoPort;

    public SeaportPredicate(CachingCarrierServicePortsService cachingServicePortsService, Integer portLocationId, boolean matchNoPort) {
        this.cachingServicePortsService = cachingServicePortsService;
        this.portLocationId = portLocationId;
        this.matchNoPort = matchNoPort;
    }

    @Override
    public boolean test(Supply supply) {
        if (portLocationId == null) {
            return matchNoPort;
        }
        final Seaport port = supply.getPort();
        if (port != null) {
            return port.getLocationId() == portLocationId;
        } else {
            SupplyDetails details = supply.getDetails();
            List<CarrierServicePort> carrierServicePorts = cachingServicePortsService.getPorts(details.getServiceId(), details.getTradeLane());
            return carrierServicePorts.stream()
                    .anyMatch(p -> portLocationId.equals(p.getLocationId()));
        }
    }
}
