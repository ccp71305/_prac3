package com.inttra.mercury.cam.dashboards.supply;

import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.dashboards.supply.model.ExpansionRow;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyZeroInteractions;

public class PortsOfEquivalenceEnricherTest {
    private GeographyClient geographyClient;
    private PortsOfEquivalenceEnricher portsOfEquivalenceEnricher;

    @Before
    public void setUp() throws Exception {
        geographyClient = mock(GeographyClient.class);
        portsOfEquivalenceEnricher = new PortsOfEquivalenceEnricher(geographyClient);
    }

    @Test
    public void shouldSkipEnrichNoPorts() {
        //given
        //when
        ArrayList<ExpansionRow> expansionRows = new ArrayList<>();
        portsOfEquivalenceEnricher.enrich(expansionRows);

        //then
        assertThat(expansionRows).isEqualTo(new ArrayList<>());
        verifyZeroInteractions(geographyClient);
    }

    @Test
    public void shouldEnrichWithPortOfEq() {
        //given
        given(geographyClient.getGeographyById(222000)).willReturn(Optional.of(getPort()));

        //when
        ExpansionRow row = ExpansionRow.builder()
                .portOfLoad(new Seaport(getPort()))
                .build();
        portsOfEquivalenceEnricher.enrich(Collections.singletonList(row));

        //then
        assertThat(row.getPortOfLoadEquivalence()).containsExactly(
                Seaport.builder()
                        .locationName("Shanghai Apt")
                        .locationId(222001)
                        .build());
    }

    private Geography getPort() {
        return Geography.builder()
                .locationId(222000)
                .locationName("Shanghai")
                .portsOfEquivalence(Collections.singletonList(
                        Geography.builder()
                                .locationName("Shanghai Apt")
                                .locationId(222001)
                                .build()))
                .build();
    }
}