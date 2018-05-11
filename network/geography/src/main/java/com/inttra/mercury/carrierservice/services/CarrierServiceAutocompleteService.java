package com.inttra.mercury.carrierservice.services;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.carrierservice.model.CarrierService;
import com.inttra.mercury.carrierservice.model.CarrierServiceAutocomplete;
import com.inttra.mercury.carrierservice.model.ServicePort;
import com.inttra.mercury.carrierservice.persistence.CarrierServiceMapper;
import com.inttra.mercury.carrierservice.utility.TradeLaneSquasher;
import com.inttra.mercury.geography.model.Continent;

import java.util.List;

import static java.util.stream.Collectors.toList;

@Singleton
public class CarrierServiceAutocompleteService {

    private final CarrierServiceMapper carrierServiceMapper;
    private final TradeLaneSquasher tradeLaneSquasher = new TradeLaneSquasher();

    @Inject
    public CarrierServiceAutocompleteService(CarrierServiceMapper carrierServiceMapper) {
        this.carrierServiceMapper = carrierServiceMapper;
    }

    public List<CarrierServiceAutocomplete> getCarrierServiceAutocompletes() {
        final List<CarrierService> carrierServices = carrierServiceMapper.getAllCarrierServices();
        return carrierServices.stream()
                .map(this::createCarrierServiceAutocomplete)
                .collect(toList());
    }

    private CarrierServiceAutocomplete createCarrierServiceAutocomplete(CarrierService carrierService) {
        final List<Continent> squashedTradeLane = tradeLaneSquasher.squash(
                carrierService.getPorts().stream()
                        .map(ServicePort::getContinent)
                        .collect(toList()));
        return CarrierServiceAutocomplete.builder()
                .serviceId(carrierService.getId())
                .carrierId(carrierService.getCarrierParticipantId())
                .serviceName(carrierService.getName())
                .squashedTradeLane(squashedTradeLane)
                .build();
    }
}
