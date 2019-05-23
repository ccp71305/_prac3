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
    private final boolean matchPortOfSupplyByPort;

    public SeaportPredicate(CachingCarrierServicePortsService cachingServicePortsService, Integer portLocationId, boolean matchPortOfSupplyByPort) {
        this.cachingServicePortsService = cachingServicePortsService;
        this.portLocationId = portLocationId;
        this.matchPortOfSupplyByPort = matchPortOfSupplyByPort;
    }

    @Override
    public boolean test(Supply supply) {
        if (portLocationId == null) {
            return true;
        }
        final Seaport port = supply.getPort();
        if (port != null && matchPortOfSupplyByPort) {
            return port.getLocationId() == portLocationId;
        } else {
            SupplyDetails details = supply.getDetails();
            List<CarrierServicePort> carrierServicePorts = cachingServicePortsService.getPorts(details.getServiceId());
            return carrierServicePorts.stream()
                    .anyMatch(p -> portLocationId.equals(p.getLocationId()));
        }
    }
}
