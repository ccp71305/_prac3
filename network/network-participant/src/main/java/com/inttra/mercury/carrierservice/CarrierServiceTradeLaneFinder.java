package com.inttra.mercury.carrierservice;

import com.inttra.mercury.carrierservice.model.ServicePort;
import com.inttra.mercury.carrierservice.model.TradeLane;

import java.util.List;
import java.util.Optional;

public class CarrierServiceTradeLaneFinder {
    private final List<ServicePort> servicePorts;

    public CarrierServiceTradeLaneFinder(List<ServicePort> servicePorts) {
        this.servicePorts = servicePorts;
    }

    public Optional<TradeLane> getTradeLane() {
        if (servicePorts == null || servicePorts.isEmpty()) {
            return Optional.empty();
        }
        ServicePort firstPort = servicePorts.get(0);
        ServicePort lastPort = servicePorts.get(servicePorts.size() - 1);
        return Optional.of(new TradeLane(firstPort.getContinent(), lastPort.getContinent()));
    }

    public Optional<TradeLane> getTradeLane(Integer portOfLoadId) {
        if (servicePorts == null || servicePorts.isEmpty()) {
            return Optional.empty();
        }
        Optional<ServicePort> portOfOriginOptional = servicePorts.stream()
                .filter(p -> portOfLoadId == p.getLocationId())
                .findFirst();
        if (portOfOriginOptional.isPresent()) {
            ServicePort portOfOrigin = portOfOriginOptional.get();
            ServicePort lastPort = servicePorts.get(servicePorts.size() - 1);
            return Optional.of(new TradeLane(portOfOrigin.getContinent(), lastPort.getContinent()));
        }
        return Optional.empty();
    }
}
