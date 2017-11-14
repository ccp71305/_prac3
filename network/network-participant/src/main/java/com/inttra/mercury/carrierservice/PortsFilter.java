package com.inttra.mercury.carrierservice;

import com.inttra.mercury.carrierservice.model.Continent;
import com.inttra.mercury.carrierservice.model.ServicePort;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalInt;
import java.util.function.Function;

import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;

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
 *  Often ports are doubled when changing direction, like: arrived to NY, start from NY,
 *  so that NA-NA are the same ports. That is the reason to return distinct list of ports.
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
            final List<ServicePort> matchingPorts = collectMatchingPorts(servicePorts,
                    firstOrigin.getAsInt(), lastDestination.getAsInt());
            return distinctByLocation(matchingPorts);
        }
        return Collections.emptyList();
    }

    private List<ServicePort> distinctByLocation(List<ServicePort> matchingPorts) {
        return matchingPorts.stream()
                .collect(toMap(ServicePort::getLocationId, Function.identity(), (first, second) -> second))
                .values().stream()
                .sorted(Comparator.comparingInt(ServicePort::getPortOrder))
                .collect(toList());
    }

    private List<ServicePort> collectMatchingPorts(List<ServicePort> servicePorts, int firstOrigin, int lastDestination) {
        return servicePorts.stream()
                .filter(servicePort -> servicePort.getContinent() == origin)
                .filter(servicePort -> servicePort.getPortOrder() >= firstOrigin)
                .filter(servicePort -> servicePort.getPortOrder() < lastDestination)
                .collect(toList());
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
