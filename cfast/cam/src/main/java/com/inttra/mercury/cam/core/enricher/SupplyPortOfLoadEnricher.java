package com.inttra.mercury.cam.core.enricher;


import com.inttra.mercury.cam.core.model.CarrierServicePort;
import com.inttra.mercury.cam.core.service.external.CachingCarrierServicePortsService;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.Collections;
import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * Sets list of ports of load to supply if supply is "by service"
 */
@Singleton
public class SupplyPortOfLoadEnricher implements Enricher<Supply> {
    private final CachingCarrierServicePortsService servicePortsService;

    @Inject
    public SupplyPortOfLoadEnricher(CachingCarrierServicePortsService servicePortsService) {
        this.servicePortsService = servicePortsService;
    }

    @Override
    public void enrich(Supply supply) {
        SupplyDetails details = supply.getDetails();
        if (SupplyBy.SERVICE == details.getSupplyBy()) {
            supply.setPortsOfLoad(getPortsOfLoad(details));
        }
    }

    private List<Integer> getPortsOfLoad(SupplyDetails details) {
        List<CarrierServicePort> ports = servicePortsService.getPorts(details.getServiceId());
        if (ports != null && !ports.isEmpty()) {
            return ports.stream()
                    .map(CarrierServicePort::getLocationId)
                    .distinct()
                    .collect(toList());
        } else {
            return Collections.emptyList();
        }
    }
}
