package com.inttra.mercury.cam.dashboards.supply;

import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.dashboards.supply.model.ExpansionRow;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Singleton
public class PortsOfEquivalenceEnricher {
    private final GeographyClient geographyClient;

    @Inject
    public PortsOfEquivalenceEnricher(GeographyClient geographyClient) {
        this.geographyClient = geographyClient;
    }

    void enrich(List<ExpansionRow> expansionRows) {
        Map<Integer, Geography> idToGeography = expansionRows.stream()
                .map(ExpansionRow::getPortOfLoad)
                .map(Seaport::getLocationId)
                .distinct()
                .map(geographyClient::getGeographyById)
                .flatMap(o -> o.map(Stream::of).orElseGet(Stream::empty))
                .collect(Collectors.toMap(Geography::getLocationId, Function.identity()));

        expansionRows.forEach(expansionRow ->
                expansionRow.populatePortsOfEquivalence(idToGeography));
    }
}
