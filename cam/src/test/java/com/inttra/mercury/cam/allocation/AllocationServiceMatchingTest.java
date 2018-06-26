package com.inttra.mercury.cam.allocation;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.cam.TestUtil;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.persistence.AllocationDao;
import com.inttra.mercury.cam.allocation.service.AllocationSearchCriteria;
import com.inttra.mercury.cam.allocation.service.AllocationService;
import com.inttra.mercury.cam.allocation.service.ForecastToRichAllocationsMapper;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.core.IdFactory;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.AuditFactory;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.service.ForecastService;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.persistence.SupplyDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class AllocationServiceMatchingTest {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private AuditService auditService;

    @Mock
    private SupplyDao supplyDao;

    @Mock
    private ContractService contractService;

    @Mock
    private AllocationDao allocationDao;

    @Mock
    private ForecastService forecastService;

    @Inject
    private IdFactory idFactory;

    @Inject
    private AuditFactory auditFactory;

    private AllocationService allocationService;

    private Forecast forecast;
    private Supply supply;

    public static <T> T fromJsonString(String jsonString, Class<T> type) {
        if (Objects.isNull(jsonString) || jsonString.isEmpty()) {
            throw new IllegalArgumentException("Empty JSON content not allowed");
        }
        try {
            return objectMapper.readValue(jsonString, type);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Before
    public void setUp() {
        String forecastJson = TestUtil.readFile("forecast.json", getClass());
        forecast = TestUtil.fromJson(forecastJson, Forecast.class);
        String supplyJson = TestUtil.readFile("supply.json", getClass());
        supply = TestUtil.fromJson(supplyJson, Supply.class);
        given(forecastService.findAllocated(any(Integer.class), any(YearAndWeek.class), any(YearAndWeek.class)))
                .willReturn(Arrays.asList(forecast));

        given(supplyDao.findOne(any(String.class))).willReturn(Optional.of(supply));

        allocationService = new AllocationService(forecastService,
                contractService, new ForecastToRichAllocationsMapper(supplyDao), null,
                auditService, auditFactory, allocationDao, null, idFactory);
    }

    private AllocationSearchCriteria createSearchCriteria() {
        return AllocationSearchCriteria.builder()
                .carrierParticipantId(120)
                .contractNumber("Contract #2")
                .sailDate(YearAndWeek.valueOf(201747))
                .portOfLoadLocationCodes(Collections.singletonList("USNYC"))
                .portOfDischargeLocationCodes(Collections.singletonList("USMIA"))
                .globalParticipantId(834286)
                .consignor("216")
                .consignee("333")
                .build();
    }

    @Test
    public void shouldFindAllocationSupplyPortMatch() {
        //given
        supply.getDetails().setSupplyBy(SupplyBy.PORT);
        supply.getPort().setLocationId(304030);
        forecast.getDetails().getPortOfLoad().setLocationId(0);
        AllocationSearchCriteria searchCriteria = createSearchCriteria();

        //when
        List<Allocation> allocations = allocationService.findAllocations("", searchCriteria);

        //then
        assertThat(allocations.size()).isEqualTo(2);
    }

    @Test
    public void shouldNotFindAllocationSupplyPortMatch() {
        //given
        supply.getDetails().setSupplyBy(SupplyBy.PORT);
        supply.getPort().setUnlocCode("SGSIN");
        forecast.getDetails().getPortOfLoad().setLocationId(0);
        forecast.getDetails().getPortOfLoad().setUnlocCode("USBAL");
        AllocationSearchCriteria searchCriteria = createSearchCriteria();

        //when
        List<Allocation> allocations = allocationService.findAllocations("", searchCriteria);

        //then
        assertThat(allocations.size()).isEqualTo(0);
    }

    @Test
    public void shouldFindAllocationForecastPortMatch() {
        //given
        supply.getDetails().setSupplyBy(SupplyBy.SERVICE);
        supply.getPort().setUnlocCode("SGSIN");
        forecast.getDetails().getPortOfLoad().setUnlocCode("USNYC");
        AllocationSearchCriteria searchCriteria = createSearchCriteria();

        //when
        List<Allocation> allocations = allocationService.findAllocations("", searchCriteria);

        //then
        assertThat(allocations.size()).isEqualTo(2);
    }

    @Test
    public void shouldNotFindAllocationForecastPortMatch() {
        //given
        supply.getDetails().setSupplyBy(SupplyBy.SERVICE);
        supply.getPort().setLocationId(304031);
        forecast.getDetails().getPortOfLoad().setLocationId(304031);
        AllocationSearchCriteria searchCriteria = createSearchCriteria();

        //when
        List<Allocation> allocations = allocationService.findAllocations("", searchCriteria);

        //then
        assertThat(allocations.size()).isEqualTo(0);
    }

    @Test
    public void shouldFindAllocationConsigneeMatch() {
        //given
        forecast.getDetails().setCustomerKey("216");

        AllocationSearchCriteria searchCriteria = createSearchCriteria();

        //when
        List<Allocation> allocations = allocationService.findAllocations("", searchCriteria);

        //then
        assertThat(allocations.size()).isEqualTo(2);
    }

    @Test
    public void shouldFindAllocationConsignorMatch() {
        //given
        forecast.getDetails().setCustomerKey("333");

        AllocationSearchCriteria searchCriteria = createSearchCriteria();

        //when
        List<Allocation> allocations = allocationService.findAllocations("", searchCriteria);

        //then
        assertThat(allocations.size()).isEqualTo(2);
    }

    @Test
    public void shouldNotFindAllocationCustomerMatch() {
        //given
        forecast.getDetails().setCustomerKey("123");

        AllocationSearchCriteria searchCriteria = createSearchCriteria();

        //when
        List<Allocation> allocations = allocationService.findAllocations("", searchCriteria);

        //then
        assertThat(allocations.size()).isEqualTo(0);
    }
}
