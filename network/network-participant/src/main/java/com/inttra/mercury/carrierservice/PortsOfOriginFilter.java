package com.inttra.mercury.carrierservice;

import com.inttra.mercury.carrierservice.model.Continent;
import com.inttra.mercury.carrierservice.model.ServicePort;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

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
public class PortsOfOriginFilter {
    private final Continent origin;
    private final Continent destination;

    public PortsOfOriginFilter(Continent origin, Continent destination) {
        this.origin = origin;
        this.destination = destination;
    }

    public List<ServicePort> filter(List<ServicePort> servicePorts) {
        if (servicePorts == null) {
            return Collections.emptyList();
        }
        Optional<Integer> firstOrigin = getFirstOrigin(servicePorts, origin);
        Optional<Integer> lastDestination = getLastDestination(servicePorts, destination);
        if (firstOrigin.isPresent() && lastDestination.isPresent()) {
            return servicePorts.stream()
                    .filter(servicePort -> servicePort.getContinent() == origin)
                    .filter(servicePort -> servicePort.getPortOrder() >= firstOrigin.get())
                    .filter(servicePort -> servicePort.getPortOrder() < lastDestination.get())
                    .collect(toList());
        }
        return Collections.emptyList();
    }

    private Optional<Integer> getFirstOrigin(List<ServicePort> servicePorts, Continent origin) {
        int firstOrigin = Integer.MAX_VALUE;
        for (ServicePort port : servicePorts) {
            if (port.getContinent() == origin) {
                firstOrigin = Math.min(port.getPortOrder(), firstOrigin);
            }
        }
        return firstOrigin == Integer.MAX_VALUE ? Optional.empty() : Optional.of(firstOrigin);
    }


    private Optional<Integer> getLastDestination(List<ServicePort> servicePorts, Continent destination) {
        int lastDest = Integer.MIN_VALUE;
        for (ServicePort port : servicePorts) {
            if (port.getContinent() == destination) {
                lastDest = Math.max(port.getPortOrder(), lastDest);
            }
        }
        return lastDest == Integer.MIN_VALUE ? Optional.empty() : Optional.of(lastDest);
    }
}
