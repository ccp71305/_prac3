package com.inttra.mercury.cam.allocation;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.cam.TestUtil;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.persistence.AllocationDao;
import com.inttra.mercury.cam.allocation.service.AllocationSearchCriteria;
import com.inttra.mercury.cam.allocation.service.AllocationService;
import com.inttra.mercury.cam.allocation.service.ForecastToRichAllocationsMapper;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.service.ForecastService;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.persistence.SupplyDao;
import com.inttra.mercury.cam.supply.service.SupplyService;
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

    @Mock
    private SupplyService supplyService;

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

        allocationService = new AllocationService(supplyService, forecastService,
                contractService, new ForecastToRichAllocationsMapper(supplyDao), null, auditService, allocationDao, null);
    }

    private AllocationSearchCriteria createSearchCriteria(int teu) {
        return new AllocationSearchCriteria(
                120,
                "Contract #2",
                201747,
                Collections.singletonList("USNYC"),
                Collections.singletonList("USMIA"),
                teu,
                190,
                834286,
                "216",
                "333",
                "22G0"
        );
    }

    @Test
    public void shouldFindAllocationSupplyPortMatch() throws Exception {
        //given
        supply.getDetails().setSupplyBy(SupplyBy.PORT);
        supply.getPort().setLocationId(304030);
        forecast.getDetails().getPortOfLoad().setLocationId(0);
        AllocationSearchCriteria searchCriteria = createSearchCriteria(5);

        //when
        List<Allocation> allocations = allocationService.findAllocations("", searchCriteria);

        //then
        assertThat(allocations.size()).isEqualTo(2);
    }

    @Test
    public void shouldNotFindAllocationSupplyPortMatch() throws Exception {
        //given
        supply.getDetails().setSupplyBy(SupplyBy.PORT);
        supply.getPort().setUnlocCode("SGSIN");
        forecast.getDetails().getPortOfLoad().setLocationId(0);
        forecast.getDetails().getPortOfLoad().setUnlocCode("USBAL");
        AllocationSearchCriteria searchCriteria = createSearchCriteria(5);

        //when
        List<Allocation> allocations = allocationService.findAllocations("", searchCriteria);

        //then
        assertThat(allocations.size()).isEqualTo(0);
    }

    @Test
    public void shouldFindAllocationForecastPortMatch() throws Exception {
        //given
        supply.getDetails().setSupplyBy(SupplyBy.SERVICE);
        supply.getPort().setUnlocCode("SGSIN");
        forecast.getDetails().getPortOfLoad().setUnlocCode("USNYC");
        AllocationSearchCriteria searchCriteria = createSearchCriteria(5);

        //when
        List<Allocation> allocations = allocationService.findAllocations("", searchCriteria);

        //then
        assertThat(allocations.size()).isEqualTo(2);
    }

    @Test
    public void shouldNotFindAllocationForecastPortMatch() throws Exception {
        //given
        supply.getDetails().setSupplyBy(SupplyBy.SERVICE);
        supply.getPort().setLocationId(304031);
        forecast.getDetails().getPortOfLoad().setLocationId(304031);
        AllocationSearchCriteria searchCriteria = createSearchCriteria(5);

        //when
        List<Allocation> allocations = allocationService.findAllocations("", searchCriteria);

        //then
        assertThat(allocations.size()).isEqualTo(0);
    }

    @Test
    public void shouldFindAllocationConsigneeMatch() throws Exception {
        //given
        forecast.getDetails().setCustomerKey("216");

        AllocationSearchCriteria searchCriteria = createSearchCriteria(5);

        //when
        List<Allocation> allocations = allocationService.findAllocations("", searchCriteria);

        //then
        assertThat(allocations.size()).isEqualTo(2);
    }

    @Test
    public void shouldFindAllocationConsignorMatch() throws Exception {
        //given
        forecast.getDetails().setCustomerKey("333");

        AllocationSearchCriteria searchCriteria = createSearchCriteria(5);

        //when
        List<Allocation> allocations = allocationService.findAllocations("", searchCriteria);

        //then
        assertThat(allocations.size()).isEqualTo(2);
    }

    @Test
    public void shouldNotFindAllocationCustomerMatch() throws Exception {
        //given
        forecast.getDetails().setCustomerKey("123");

        AllocationSearchCriteria searchCriteria = createSearchCriteria(5);

        //when
        List<Allocation> allocations = allocationService.findAllocations("", searchCriteria);

        //then
        assertThat(allocations.size()).isEqualTo(0);
    }
}
