package com.inttra.mercury.carrierservice;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.carrierservice.model.Continent;
import com.inttra.mercury.carrierservice.model.Direction;
import com.inttra.mercury.carrierservice.model.ServicePort;
import org.junit.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class PortsOfOriginFilterTest {
    private final List<ServicePort> ports_AF_AS_AF_OC = ImmutableList.of(
            createPort(Continent.AF, 1),
            createPort(Continent.AF, 2),
            createPort(Continent.AS, 3),
            createPort(Continent.AS, 4),
            createPort(Continent.AF, 5),
            createPort(Continent.AF, 6),
            createPort(Continent.OC, 7),
            createPort(Continent.OC, 8)
    );

    @Test
    public void shouldReturnPortsOfOrigin() {
        //given
        //when
        PortsOfOriginFilter filter = new PortsOfOriginFilter(Continent.AF, Continent.AS);
        List<ServicePort> portsOfOrigin = filter.filter(ports_AF_AS_AF_OC);

        //then
        assertThat(portsOfOrigin).containsExactly(ports_AF_AS_AF_OC.get(0), ports_AF_AS_AF_OC.get(1));
    }

    @Test
    public void shouldReturnSplitPortsOfOrigin() {
        //given
        //when
        PortsOfOriginFilter filter = new PortsOfOriginFilter(Continent.AF, Continent.OC);
        List<ServicePort> portsOfOrigin = filter.filter(ports_AF_AS_AF_OC);

        //then
        assertThat(portsOfOrigin).containsExactly(ports_AF_AS_AF_OC.get(0), ports_AF_AS_AF_OC.get(1),
                ports_AF_AS_AF_OC.get(4), ports_AF_AS_AF_OC.get(5));
    }

    @Test
    public void shouldReturnMiddlePortsOfOrigin() {
        //given
        //when
        PortsOfOriginFilter filter = new PortsOfOriginFilter(Continent.AS, Continent.AF);
        List<ServicePort> portsOfOrigin = filter.filter(ports_AF_AS_AF_OC);

        //then
        assertThat(portsOfOrigin).containsExactly(ports_AF_AS_AF_OC.get(2), ports_AF_AS_AF_OC.get(3));
    }

    @Test
    public void shouldReturnEmptyListIfNoMatch() {
        //given
        //when
        PortsOfOriginFilter filter = new PortsOfOriginFilter(Continent.OC, Continent.AF);
        List<ServicePort> portsOfOrigin = filter.filter(ports_AF_AS_AF_OC);

        //then
        assertThat(portsOfOrigin).isEmpty();
    }

    @Test
    public void shouldReturnEmptyListIfNullPorts() {
        //given
        //when
        PortsOfOriginFilter filter = new PortsOfOriginFilter(Continent.OC, Continent.AF);
        List<ServicePort> portsOfOrigin = filter.filter(null);

        //then
        assertThat(portsOfOrigin).isEmpty();
    }
    private ServicePort createPort(Continent continent, int portOrder) {
        return new ServicePort(1, 100, 1000, Direction.X, portOrder, -1, continent);
    }
}
