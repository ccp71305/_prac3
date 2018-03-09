package com.inttra.mercury.oceanschedules.process.inbound;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.Port;
import com.inttra.mercury.oceanschedules.process.inbound.models.PortPairSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.util.EdifactPortType;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.SerializationUtils;

import java.lang.reflect.InvocationTargetException;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.LinkedHashSet;
import java.util.ArrayList;
import java.util.function.BiFunction;

@Singleton
public class PortPairGenerator {

    private final PortPairSchedule portPairSchedule = new PortPairSchedule();

    public Set<PortPairSchedule> getPortPairs(CanonicalSchedule canonicalSchedule) throws IllegalAccessException, InvocationTargetException {
        BeanUtils.copyProperties(portPairSchedule, canonicalSchedule);
        Set<PortPairSchedule> portPairSchedules = new HashSet<>();
        Multimap<Port, Port> originDeparturePermutations = HashMultimap.create();
        Set<Port> portsSet = new LinkedHashSet<>(canonicalSchedule.getPorts());
        List<Port> ports = new ArrayList<>(portsSet);
        for (int i = 0; i < ports.size(); i++) {
            if (EdifactPortType.PORT_OF_LOADING.getAttribute().equalsIgnoreCase(ports.get(i).getPortType()) ||
                    EdifactPortType.PLACE_OF_RECEIPT.getAttribute().equalsIgnoreCase(ports.get(i).getPortType())) {
                for (int c = i + 1; c < ports.size(); c++) {
                    if (EdifactPortType.PLACE_OF_DELIVERY.getAttribute().equalsIgnoreCase(ports.get(c).getPortType()) ||
                            EdifactPortType.PORT_OF_DISCHARGE.getAttribute().equalsIgnoreCase(ports.get(c).getPortType())) {
                        originDeparturePermutations.put(ports.get(i), ports.get(c));
                    }
                }

            }
        }
        buildPortPairSchedules(originDeparturePermutations, portPairSchedules);
        return portPairSchedules;
    }

    private void buildPortPairSchedules(Multimap<Port, Port> originDeparturePermutations, Set<PortPairSchedule> portPairSchedules) {
        if (originDeparturePermutations != null) {
            originDeparturePermutations.keySet().forEach((Port origin) -> {
                Collection<Port> destinationValues = originDeparturePermutations.get(origin);
                destinationValues.forEach((Port destination) -> {
                    PortPairSchedule portPairScheduleClone = SerializationUtils.clone(portPairSchedule);
                    setOriginPortPairScheduleValues(origin, portPairScheduleClone);
                    setDestinationPortPairScheduleValues(destination, portPairScheduleClone);
                    portPairSchedules.add(portPairScheduleClone);
                });
            });
        }
    }

    private void setOriginPortPairScheduleValues(Port origin, PortPairSchedule portPairScheduleClone) {
        portPairScheduleClone.setLoadPortType(origin.getPortType());
        portPairScheduleClone.setLoadPortUnLocCode(origin.getUnLocCode());
        portPairScheduleClone.setLoadPortLocationId(origin.getLocationId());
        portPairScheduleClone.setLoadPortName(origin.getName());
        portPairScheduleClone.setLoadPortDepartureDate(origin.getDepartureDate());
        portPairScheduleClone.setLoadPortActualDepartureIndicator(origin.getActualDepartureIndicator());
        portPairScheduleClone.setLoadPortArrivalDate(origin.getArrivalDate());
        portPairScheduleClone.setLoadPortActualArrivalIndicator(origin.getActualArrivalIndicator());
    }

    private void setDestinationPortPairScheduleValues(Port destination, PortPairSchedule portPairScheduleClone) {
        portPairScheduleClone.setDestinationPortType(destination.getPortType());
        portPairScheduleClone.setDestinationPortUnLocCode(destination.getUnLocCode());
        portPairScheduleClone.setDestinationPortLocationId(destination.getLocationId());
        portPairScheduleClone.setDestinationPortName(destination.getName());
        portPairScheduleClone.setDestinationPortDepartureDate(destination.getDepartureDate());
        portPairScheduleClone.setDestinationPortActualDepartureIndicator(destination.getActualDepartureIndicator());
        portPairScheduleClone.setDestinationPortArrivalDate(destination.getArrivalDate());
        portPairScheduleClone.setDestinationPortActualArrivalIndicator(destination.getActualArrivalIndicator());
    }
}
