package com.inttra.mercury.cam.supply.search;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.model.CarrierServicePort;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.service.external.CachingCarrierServicePortsService;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyDetails;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

import static java.util.stream.Collectors.toList;

@Singleton
public class SupplyManualSearchService {
    private final SearchResultsSortComparator searchResultsSortComparator = new SearchResultsSortComparator();
    private final CachingCarrierServicePortsService cachingServicePortsService;

    @Inject
    SupplyManualSearchService(CachingCarrierServicePortsService cachingServicePortsService) {
        this.cachingServicePortsService = cachingServicePortsService;
    }

    public List<Supply> search(List<Supply> supplies, ManualSearchCriteria criteria) {
        return supplies.stream()
                .filter(new SeaportPredicate(criteria.getPortOfLoadLocationId(), criteria.getCarrierServiceId()))
                .filter(criteria.getRateTypePredicate())
                .filter(criteria.getCarrierIdPredicate())
                .filter(criteria.getContractIdPredicate())
                .filter(criteria.getCarrierServiceIdPredicate())
                .sorted(searchResultsSortComparator)
                .collect(toList());
    }

    class SeaportPredicate implements Predicate<Supply> {
        private final Integer portLocationId;
        private final Integer carrierServiceId;

        SeaportPredicate(Integer portLocationId, Integer carrierServiceId) {
            this.portLocationId = portLocationId;
            this.carrierServiceId = carrierServiceId;
        }

        @Override
        public boolean test(Supply supply) {
            if (portLocationId == null) {
                return true;
            }
            final Seaport port = supply.getPort();
            if (port != null) {
                return port.getLocationId() == portLocationId;
            }
            if (carrierServiceId == null) { // so sense to search by port if provided service includes the port
                SupplyDetails details = supply.getDetails();
                List<CarrierServicePort> carrierServicePorts = cachingServicePortsService.getPorts(details.getServiceId(), details.getTradeLane());
                Optional<CarrierServicePort> portOptional = carrierServicePorts.stream()
                        .filter(p -> portLocationId.equals(p.getLocationId()))
                        .findFirst();
                return portOptional.isPresent();
            }
            return true;
        }
    }
}
