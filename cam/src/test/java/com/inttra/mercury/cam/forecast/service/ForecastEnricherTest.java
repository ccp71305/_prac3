package com.inttra.mercury.cam.forecast.service;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.model.Location;
import com.inttra.mercury.cam.core.model.LocationIdentifier;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.model.ForecastExternalData;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class ForecastEnricherTest {

    private ForecastEnricher forecastEnricher;

    private Forecast forecast;

    @Before
    public void setUp() throws Exception {
        forecastEnricher = new ForecastEnricher();
        forecast = createForecast();
    }

    private Forecast createForecast() {
        final Forecast forecast = new Forecast();
        final ForecastDetails details = ForecastDetails.builder()
                .portOfLoad(new Seaport())
                .portOfDischarge(new Seaport())
                .build();

        forecast.setDetails(details);
        return forecast;
    }

    @Test
    public void enrich_shouldSetGlobalParticipantId() {
        // given
        final int globalParticipantId = 12;
        final ForecastExternalData externalData = ForecastExternalData.builder()
                .globalParticipantId(globalParticipantId)
                .build();

        // when
        forecastEnricher.enrichWithExternalData(forecast, externalData);


        // then
        assertThat(forecast.getGlobalParticipantId()).isNotNull().isEqualTo(globalParticipantId);
    }

    @Test
    public void enrich_shouldSetPortsUNLOCCodes() {
        // given
        final String code1 = "code1";
        final String code2 = "code2";
        final Location pol = createPortLocation(code1);
        final Location pod = createPortLocation(code2);
        final ForecastExternalData externalData = ForecastExternalData.builder()
                .portOfLoad(pol)
                .portOfDischarge(pod)
                .build();

        // when
        forecastEnricher.enrichWithExternalData(forecast, externalData);


        // then
        final ForecastDetails details = forecast.getDetails();
        assertThat(details.getPortOfLoad().getUnlocCode()).isNotNull().isEqualTo(code1);
        assertThat(details.getPortOfDischarge().getUnlocCode()).isNotNull().isEqualTo(code2);
    }

    @Test
    public void enrich_shouldSetCustomerName() {
        // given
        final NetworkParticipant customerNetworkParticipant = new NetworkParticipant(1, "Nike Global", null, null, 1);
        final ForecastExternalData externalData = ForecastExternalData.builder()
                .customer(customerNetworkParticipant)
                .build();

        // when
        forecastEnricher.enrichWithExternalData(forecast, externalData);

        // then
        final ForecastDetails details = forecast.getDetails();
        assertThat(details.getCustomerName()).isNotNull().isEqualTo(customerNetworkParticipant.getName());
    }

    @Test
    public void enrich_shouldEnrichAllocationPreferences_contractNumberAndCarrierName() {
        // given
        final String cNumber1 = "contractNumber1";
        final String cNumber2 = "contractNumber2";
        final String contractId1 = "1|contractNumber1|222|444";
        final String contractId2 = "2|contractNumber2|555|666";
        final String carrier1 = "carrier1";
        final String carrier2 = "carrier2";
        final Integer carrierId1 = 101;
        final Integer carrierId2 = 102;
        final AllocationPreference ap1 = createAllocationPreference(contractId1, carrierId1);
        final AllocationPreference ap2 = createAllocationPreference(contractId2, carrierId2);
        forecast.getDetails().setAllocationPreferences(ImmutableList.of(ap1, ap2));
        final ForecastExternalData externalData = ForecastExternalData.builder()
                .contracts(ImmutableMap.of(
                        contractId1, Contract.builder().contractNumber(cNumber1).carrierName(carrier1).build(),
                        contractId2, Contract.builder().contractNumber(cNumber2).carrierName(carrier2).build()
                ))
                .build();

        // when
        forecastEnricher.enrichWithExternalData(forecast, externalData);

        // then
        final List<AllocationPreference> preferences = forecast.getDetails().getAllocationPreferences();
        assertThat(preferences.get(0).getContractId()).isEqualTo(contractId1);
        assertThat(preferences.get(0).getContractNumber()).isEqualTo(cNumber1);
        assertThat(preferences.get(0).getCarrierParticipantId()).isEqualTo(carrierId1);
        assertThat(preferences.get(0).getCarrierName()).isEqualTo(carrier1);

        assertThat(preferences.get(1).getContractId()).isEqualTo(contractId2);
        assertThat(preferences.get(1).getContractNumber()).isEqualTo(cNumber2);
        assertThat(preferences.get(1).getCarrierParticipantId()).isEqualTo(carrierId2);
        assertThat(preferences.get(1).getCarrierName()).isEqualTo(carrier2);
    }

    @Test
    public void shouldEnrichContainerType() {
        // given
        final ContainerType containerType = new ContainerType("L5R1", 45, 9.5f, "45 Reefer High Cube", 1, "L5R1",2);
        final ForecastExternalData externalData = ForecastExternalData.builder()
                .containerType(containerType)
                .build();

        // when
        forecastEnricher.enrichWithExternalData(forecast, externalData);

        // then
        final ForecastDetails details = forecast.getDetails();
        assertThat(details.getContainerTypeDescription()).isEqualTo(containerType.getDescription());
    }

    private AllocationPreference createAllocationPreference(final String contractId, final Integer carrierId) {
        return AllocationPreference.builder()
                .contractId(contractId)
                .carrierParticipantId(carrierId)
                .build();
    }

    private Location createPortLocation(final String code1) {
        final LocationIdentifier identifier = LocationIdentifier.builder()
                .type(Location.UNLOCODE)
                .value(code1)
                .build();
        return Location.builder()
                .identifiers(ImmutableList.of(identifier))
                .build();
    }
}