package com.inttra.mercury.carrierservice;

import com.inttra.mercury.carrierservice.model.Continent;
import com.inttra.mercury.carrierservice.model.ServicePort;

import java.util.Collections;
import java.util.List;
import java.util.OptionalInt;

import static java.util.stream.Collectors.toList;

/**
 * Each Carrier Service has list of ports, each port assigned to continent.
 * It is possible to represent Carrier Service as sequence of continents:
 *
 *  Example CMA - Victory Bridge: EU-EU-EU-EU-NA-NA-NA-NA-EU
 *
 *  For trade lane EU-NA first 4 EU ports are ports of origin, but not the last one.
 *  For trade lane NA-EU all NA ports are ports of origin.
 *  For trade lane AS-NA - no ports available.
 *
 *  Filter returns all ports of origin which are before the destination.
 */
public class PortsFilter {
    private final Continent origin;
    private final Continent destination;

    public PortsFilter(Continent origin, Continent destination) {
        this.origin = origin;
        this.destination = destination;
    }

    public List<ServicePort> getPortsOfOrigin(List<ServicePort> servicePorts) {
        if (servicePorts == null) {
            return Collections.emptyList();
        }
        OptionalInt firstOrigin = getFirstOrigin(servicePorts, origin);
        OptionalInt lastDestination = getLastDestination(servicePorts, destination);
        if (firstOrigin.isPresent() && lastDestination.isPresent()) {
            return servicePorts.stream()
                    .filter(servicePort -> servicePort.getContinent() == origin)
                    .filter(servicePort -> servicePort.getPortOrder() >= firstOrigin.getAsInt())
                    .filter(servicePort -> servicePort.getPortOrder() < lastDestination.getAsInt())
                    .collect(toList());
        }
        return Collections.emptyList();
    }

    private OptionalInt getFirstOrigin(List<ServicePort> servicePorts, Continent origin) {
        return servicePorts.stream()
                .filter(port -> port.getContinent() == origin)
                .mapToInt(ServicePort::getPortOrder).min();
    }

    private OptionalInt getLastDestination(List<ServicePort> servicePorts, Continent destination) {
        return servicePorts.stream()
                .filter(port -> port.getContinent() == destination)
                .mapToInt(ServicePort::getPortOrder).max();
    }
}
