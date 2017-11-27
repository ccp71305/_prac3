package com.inttra.mercury.cam.supply.service;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.core.enricher.SupplyPortOfLoadEnricher;
import com.inttra.mercury.cam.contract.service.ContractTrackerService;
import com.inttra.mercury.cam.core.model.CarrierService;
import com.inttra.mercury.cam.core.model.CarrierServicePort;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.external.CachingCarrierServicePortsService;
import com.inttra.mercury.cam.core.service.external.CarrierServiceServiceClient;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.service.ForecastService;
import com.inttra.mercury.cam.supply.model.MatchedSupply;
import com.inttra.mercury.cam.supply.model.MultiSupply;
import com.inttra.mercury.cam.supply.model.MultiSupplyExternalData;
import com.inttra.mercury.cam.supply.model.RatedWeeklyQuantity;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import com.inttra.mercury.cam.supply.persistence.SupplyDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDate;
import java.time.temporal.IsoFields;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class SupplyBestMatchServiceTest {

    private static final Integer COMPANY_ID = 1;
    private static final Integer CARRIER_ID = 101;
    private static final Integer CARRIER_ID_102 = 102;
    private static final String CARRIER_NAME = "Slomo";
    private static final String CONTRACT_ID = "BINDED";
    private static final Integer SERVICE_ID = 999;
    private static final Seaport NEW_YORK = new Seaport(10, "USNYC", "New York", 1, "AS");
    private static final Seaport SHANGHAI = new Seaport(100, "CNSHA", "Shanghai", 1, "AS");

    @Mock
    CarrierServiceServiceClient serviceServiceClient;

    @Mock
    GeographyClient geographyClient;

    private AuditService auditService = new AuditService();

    @Mock
    private ContractService contractService;

    @Mock
    private ForecastService forecastService;

    @Mock
    private ContractTrackerService contractTrackerService;

    @Mock
    private NetworkParticipantServiceClient networkParticipantServiceClient;

    @Mock
    private User user;

    @Mock
    private SupplyDao supplyDao;

    @InjectMocks
    private SupplyExternalDataCollector collector;

    @Mock
    private SupplyExternalDataValidator validator;

    @Mock
    private SupplyPortOfLoadEnricher supplyEnricher;

    private SupplyBestMatchService supplyBestMatchService;

    @Before
    public void before() {
        SupplyService supplyService = new SupplyService(
                supplyDao,
                networkParticipantServiceClient,
                collector,
                validator,
                new SupplyFactory(auditService),
                auditService,
                supplyEnricher,
                contractTrackerService);
        supplyBestMatchService = new SupplyBestMatchService(supplyService, new CachingCarrierServicePortsService(serviceServiceClient));
    }

    @Test
    public void shouldFindMatchingSupplies() throws Exception {
        //given
        when(networkParticipantServiceClient.getGlobalParticipantId(COMPANY_ID)).thenReturn(COMPANY_ID);

        MultiSupplyExternalData externalData = mock(MultiSupplyExternalData.class);

        NetworkParticipant participant = new NetworkParticipant();
        participant.setInttraCompanyId(CARRIER_ID);
        participant.setGlobalParentId(COMPANY_ID);
        participant.setId(CARRIER_ID);
        participant.setName(CARRIER_NAME);
        when(externalData.getCarrier()).thenReturn(participant);

        CarrierService service = new CarrierService();
        service.setId(SERVICE_ID);
        service.setName("INTTRACONT");
        when(externalData.getCarrierService()).thenReturn(service);

        when(externalData.getSeaports()).thenReturn(Arrays.asList(SHANGHAI, NEW_YORK));

        Contract contract = new Contract();
        contract.setContractNumber("c3po");
        when(externalData.getContract()).thenReturn(new Contract());

        List<Supply> supplies = new ArrayList<>();
        SupplyFactory factory = new SupplyFactory(auditService);
        supplies.addAll(factory.createSupplies(user, generateMultiSupply(COMPANY_ID, SHANGHAI, 201750, 1,
                RateType.NAC, CARRIER_ID, CARRIER_NAME, CONTRACT_ID, SERVICE_ID), externalData));
        supplies.addAll(factory.createSupplies(user, generateMultiSupply(COMPANY_ID, SHANGHAI, 201750, 1,
                RateType.FAK, null, null, null, null), externalData));
        supplies.addAll(factory.createSupplies(user, generateMultiSupply(COMPANY_ID, SHANGHAI, 201750, 1,
                RateType.NAC, CARRIER_ID, CARRIER_NAME, null, null), externalData));
        supplies.addAll(factory.createSupplies(user, generateMultiSupply(COMPANY_ID, NEW_YORK, 201750, 1,
                RateType.NAC, CARRIER_ID, CARRIER_NAME, CONTRACT_ID, SERVICE_ID), externalData));

        when(supplyDao.findSupplies(COMPANY_ID, YearAndWeek.valueOf(201750), YearAndWeek.valueOf(201750))).thenReturn(supplies);

        Forecast forecast = generateForecast(201750, COMPANY_ID, SHANGHAI);
        List<AllocationPreference> allocationPreferences = forecast.getDetails().getAllocationPreferences();
        allocationPreferences.add(generateAllocationPreferences(RateType.FAK, null, null, null, null));
        allocationPreferences.add(generateAllocationPreferences(RateType.NAC, CARRIER_ID, CARRIER_NAME, CONTRACT_ID, SERVICE_ID));

        //when
        MatchedSupply supply = supplyBestMatchService.findMatchedSupplies(COMPANY_ID, forecast);

        //then
        assertNotNull(supply.getAllocationPreferenceMatches());
        assertEquals(2, supply.getAllocationPreferenceMatches().size());

        List<Supply> ap1Matches = supply.getAllocationPreferenceMatches().get(0);

        assertEquals(1, ap1Matches.size());

        ap1Matches.forEach(s -> {
            assertMatchedSupply(s, forecast, allocationPreferences.get(0));
        });

        List<Supply> ap2Matches = supply.getAllocationPreferenceMatches().get(1);
        assertEquals(1, ap2Matches.size());
        ap2Matches.forEach(s -> {
            assertMatchedSupply(s, forecast, allocationPreferences.get(1));
        });
    }

    private void assertMatchedSupply(Supply supply, Forecast forecast, AllocationPreference preference) {
        assertEquals(forecast.getDetails().getPortOfLoad().getLocationId(), supply.getPort().getLocationId());
        assertEquals(forecast.getYearAndWeek(), supply.getYearAndWeek());
        assertEquals(preference.getRateType(), supply.getRateType());
        assertEquals(preference.getCarrierParticipantId(), supply.getDetails().getCarrierParticipantId());
        assertEquals(preference.getContractId(), supply.getDetails().getContractId());
        assertEquals(preference.getServiceId(), supply.getDetails().getServiceId());
    }

    @Test
    public void shouldFindFAK() throws Exception {
        // given
        final List<Supply> supplies = new ArrayList<>();
        supplies.add(Supply.builder().rateType(RateType.FAK)
                .yearAndWeek(201750)
                .port(SHANGHAI)
                .details(SupplyDetails.builder()
                        .carrierParticipantId(CARRIER_ID)
                        .carrierName(CARRIER_NAME)
                        .contractId(CONTRACT_ID)
                        .serviceId(SERVICE_ID)
                        .build())
                .build());

        List<AllocationPreference> allocationPreferences = new ArrayList<>();
        allocationPreferences.add(generateAllocationPreferences(RateType.FAK, CARRIER_ID, null, null, null));
        allocationPreferences.add(generateAllocationPreferences(RateType.NAC, null, null, null, null));

        final Forecast forecast = Forecast.builder()
                .yearAndWeek(201750)
                .details(ForecastDetails.builder()
                        .portOfLoad(SHANGHAI)
                        .allocationPreferences(allocationPreferences)
                        .build())
                .build();

        // when
        final MatchedSupply supply = supplyBestMatchService.findMatchedSupplies(supplies, forecast);

        //then
        assertNotNull(supply.getAllocationPreferenceMatches());
        assertEquals(2, supply.getAllocationPreferenceMatches().size());
        assertEquals(1, supply.getAllocationPreferenceMatches().get(0).size());
        assertEquals(0, supply.getAllocationPreferenceMatches().get(1).size());

        final List<Supply> ap1Matches = supply.getAllocationPreferenceMatches().get(0);
        assertEquals(supplies.get(0), ap1Matches.get(0));


    }

    @Test
    public void shouldFindFAKAsSecond() throws Exception {
        // given
        final List<Supply> supplies = new ArrayList<>();
        supplies.add(Supply.builder().rateType(RateType.FAK)
                .yearAndWeek(201750)
                .port(SHANGHAI)
                .details(SupplyDetails.builder()
                        .carrierParticipantId(CARRIER_ID)
                        .carrierName(CARRIER_NAME)
                        .contractId(CONTRACT_ID)
                        .serviceId(SERVICE_ID)
                        .build())
                .build());

        List<AllocationPreference> allocationPreferences = new ArrayList<>();
        allocationPreferences.add(generateAllocationPreferences(RateType.NAC, null, null, null, null));
        allocationPreferences.add(generateAllocationPreferences(RateType.FAK, null, null, null, null));

        final Forecast forecast = Forecast.builder()
                .yearAndWeek(201750)
                .details(ForecastDetails.builder()
                        .portOfLoad(SHANGHAI)
                        .allocationPreferences(allocationPreferences)
                        .build())
                .build();

        // when
        final MatchedSupply supply = supplyBestMatchService.findMatchedSupplies(supplies, forecast);

        //then
        assertNotNull(supply.getAllocationPreferenceMatches());
        assertEquals(2, supply.getAllocationPreferenceMatches().size());
        assertEquals(0, supply.getAllocationPreferenceMatches().get(0).size());
        assertEquals(1, supply.getAllocationPreferenceMatches().get(1).size());

        final List<Supply> ap2Matches = supply.getAllocationPreferenceMatches().get(1);
        assertEquals(supplies.get(0), ap2Matches.get(0));
    }

    @Test
    public void shouldFindNACCarrierContract() throws Exception {
        // given
        final List<Supply> supplies = new ArrayList<>();
        supplies.add(Supply.builder().rateType(RateType.NAC)
                .yearAndWeek(201750)
                .port(SHANGHAI)
                .details(SupplyDetails.builder()
                        .carrierParticipantId(CARRIER_ID)
                        .carrierName(CARRIER_NAME)
                        .contractId(CONTRACT_ID)
                        .serviceId(SERVICE_ID)
                        .build())
                .build());
        supplies.add(Supply.builder().rateType(RateType.FAK)
                .yearAndWeek(201750)
                .port(SHANGHAI)
                .details(SupplyDetails.builder()
                        .carrierParticipantId(CARRIER_ID)
                        .carrierName(CARRIER_NAME)
                        .contractId(CONTRACT_ID)
                        .serviceId(SERVICE_ID)
                        .build())
                .build());

        List<AllocationPreference> allocationPreferences = new ArrayList<>();
        allocationPreferences.add(generateAllocationPreferences(RateType.NAC, CARRIER_ID, null, null, null));

        final Forecast forecast = Forecast.builder()
                .yearAndWeek(201750)
                .details(ForecastDetails.builder()
                        .portOfLoad(SHANGHAI)
                        .allocationPreferences(allocationPreferences)
                        .build())
                .build();

        // when
        final MatchedSupply supply = supplyBestMatchService.findMatchedSupplies(supplies, forecast);

        //then
        assertNotNull(supply.getAllocationPreferenceMatches());
        assertEquals(1, supply.getAllocationPreferenceMatches().size());
        assertEquals(1, supply.getAllocationPreferenceMatches().get(0).size());

        final List<Supply> ap1Matches = supply.getAllocationPreferenceMatches().get(0);
        assertEquals(supplies.get(0), ap1Matches.get(0));
    }

    @Test
    public void shouldFindNACCarrierContractService() throws Exception {
        // given
        final List<Supply> supplies = new ArrayList<>();
        supplies.add(Supply.builder().rateType(RateType.NAC)
                .yearAndWeek(201750)
                .port(SHANGHAI)
                .details(SupplyDetails.builder()
                        .carrierParticipantId(CARRIER_ID)
                        .carrierName(CARRIER_NAME)
                        .contractId(CONTRACT_ID)
                        .serviceId(SERVICE_ID)
                        .build())
                .build());
        supplies.add(Supply.builder().rateType(RateType.NAC)
                .yearAndWeek(201750)
                .port(SHANGHAI)
                .details(SupplyDetails.builder()
                        .carrierParticipantId(CARRIER_ID_102)
                        .carrierName(CARRIER_NAME)
                        .contractId(CONTRACT_ID)
                        .serviceId(SERVICE_ID)
                        .build())
                .build());

        List<AllocationPreference> allocationPreferences = new ArrayList<>();
        allocationPreferences.add(generateAllocationPreferences(RateType.NAC, CARRIER_ID, null, CONTRACT_ID, SERVICE_ID));

        final Forecast forecast = Forecast.builder()
                .yearAndWeek(201750)
                .details(ForecastDetails.builder()
                        .portOfLoad(SHANGHAI)
                        .allocationPreferences(allocationPreferences)
                        .build())
                .build();

        // when
        final MatchedSupply supply = supplyBestMatchService.findMatchedSupplies(supplies, forecast);

        //then
        assertNotNull(supply.getAllocationPreferenceMatches());
        assertEquals(1, supply.getAllocationPreferenceMatches().size());
        assertEquals(1, supply.getAllocationPreferenceMatches().get(0).size());

        final List<Supply> ap1Matches = supply.getAllocationPreferenceMatches().get(0);
        assertEquals(supplies.get(0), ap1Matches.get(0));
    }

    public Forecast generateForecast(int yearAndWeek, Integer companyId, Seaport seaport) {
        List<AllocationPreference> allocationPreferences = new ArrayList<>();
        ForecastDetails forecastDetails = ForecastDetails.builder()
                .allocationPreferences(allocationPreferences)
                .portOfLoad(seaport)
                .build();

        Forecast forecast = Forecast.builder()
                .globalParticipantId(companyId)
                .quantity(100)
                .version(1)
                .yearAndWeek(yearAndWeek)
                .details(forecastDetails)
                .build();
        return forecast;
    }

    private AllocationPreference generateAllocationPreferences(RateType rateType, Integer carrierId, String carrierName,
                                                               String contractId, Integer serviceId) {
        return AllocationPreference.builder()
                .rateType(rateType)
                .carrierParticipantId(carrierId)
                .carrierName(carrierName)
                .contractId(contractId)
                .serviceId(serviceId)
                .build();
    }

    private MultiSupply generateMultiSupply(int participantId, Seaport seaport, int yearAndWeekFrom, int numWeeks, RateType rateType, Integer carrierId,
                                            String carrierName, String contractId, Integer serviceId) {

        MultiSupply multiSupply = new MultiSupply();

        SupplyDetails supplyDetails = new SupplyDetails();
        supplyDetails.setCarrierParticipantId(carrierId);
        supplyDetails.setCarrierName(carrierName);
        supplyDetails.setContractId(contractId);
        supplyDetails.setServiceId(serviceId);
        supplyDetails.setSupplyBy(SupplyBy.PORT);

        multiSupply.setDetails(supplyDetails);


        List<RatedWeeklyQuantity> ratedWeeklyQuantities = new ArrayList<>();
        multiSupply.setSupplies(ratedWeeklyQuantities);

        Random r = new Random();
        IntStream intgen = r.ints(numWeeks, 1, 501);

        int yearAndWeek = yearAndWeekFrom;
        for (int i = 0; i < numWeeks; i++) {
            RatedWeeklyQuantity ratedWeeklyQuantity = new RatedWeeklyQuantity();
            ratedWeeklyQuantity.setPortLocationId(seaport.getLocationId());
            ratedWeeklyQuantity.setRateType(rateType);
            ratedWeeklyQuantity.setYearAndWeek(yearAndWeek);
            ratedWeeklyQuantity.setTeuQuantity(r.nextInt(501));

            ratedWeeklyQuantities.add(ratedWeeklyQuantity);
            yearAndWeek = incrementYearAndWeek(yearAndWeek);
        }

        return multiSupply;
    }

    private int incrementYearAndWeek(int yearAndWeek) {
        LocalDate date = LocalDate.now();
        long maxWeeks = IsoFields.WEEK_OF_WEEK_BASED_YEAR.rangeRefinedBy(date).getMaximum();
        if (yearAndWeek % 100 >= maxWeeks) {
            return (yearAndWeek / 100) * 100 + 1;
        } else {
            return ++yearAndWeek;
        }
    }

    @Test
    public void shouldMatchSuppliesByService() {
        //given
        given(serviceServiceClient.getPorts(100, "AS-AF"))
                .willReturn(ImmutableList.of(
                        new CarrierServicePort(100, 10),
                        new CarrierServicePort(100, 20)
                ));
        Supply supply = Supply.builder()
                .rateType(RateType.FAK)
                .details(SupplyDetails.builder()
                        .supplyBy(SupplyBy.SERVICE)
                        .serviceId(100)
                        .tradeLane("AS-AF")
                        .build())
                .build();
        //when
        MatchedSupply result = supplyBestMatchService.findMatchedSupplies(ImmutableList.of(supply),
                Forecast.builder()
                        .details(ForecastDetails.builder()
                                .portOfLoad(new Seaport(20))
                                .allocationPreferences(ImmutableList.of(
                                        AllocationPreference.builder()
                                                .rateType(RateType.FAK)
                                                .build()
                                ))
                                .build())
                        .build());

        //then
        assertThat(result.getAllocationPreferenceMatches())
                .isNotEmpty().hasSize(1);
        assertThat(result.getAllocationPreferenceMatches().get(0)).containsOnly(supply);
        verify(serviceServiceClient).getPorts(100, "AS-AF");
    }
}
