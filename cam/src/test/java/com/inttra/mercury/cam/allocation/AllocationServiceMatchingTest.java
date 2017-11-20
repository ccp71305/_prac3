package com.inttra.mercury.cam.allocation;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.service.AllocationSearchCriteria;
import com.inttra.mercury.cam.allocation.service.AllocationService;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.service.ForecastService;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.service.SupplyService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class AllocationServiceMatchingTest {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private SupplyService supplyService;

    @Mock
    private ForecastService forecastService;

    @InjectMocks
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
        forecast = fromJsonString(getFileContents("com/inttra/mercury/cam/allocation/forecast.json"), Forecast.class);
        supply = fromJsonString(getFileContents("com/inttra/mercury/cam/allocation/supply.json"), Supply.class);
        given(forecastService.find(any(Integer.class), any(YearAndWeek.class), any(YearAndWeek.class))).willReturn(Arrays.asList(forecast));
        given(supplyService.findOne(any(Integer.class), any(String.class))).willReturn(Optional.of(supply));
    }

    private AllocationSearchCriteria createSearchCriteria(int teu) {
        return new AllocationSearchCriteria(
                120,
                "Contract #2",
                201747,
                304030,
                302842,
                teu,
                190,
                834286,
                216,
                333,
                "22G0"
        );
    }

    @Test
    public void shouldFindAllocationExactTeuMatch() throws Exception {
        //when
        AllocationSearchCriteria searchCriteria = createSearchCriteria(5);
        Optional<Allocation> allocations = allocationService.findAllocations(searchCriteria);

        //then
        assertThat(allocations.isPresent()).isTrue();
    }

    @Test
    public void shouldFindAllocationWithHigherTEU() throws Exception {
        //when
        AllocationSearchCriteria searchCriteria = createSearchCriteria(3);
        Optional<Allocation> allocations = allocationService.findAllocations(searchCriteria);

        //then
        assertThat(allocations.isPresent()).isTrue();
    }

    @Test
    public void shouldNotFindAllocationsTEUMismatch() throws Exception {
        //when
        AllocationSearchCriteria searchCriteria = createSearchCriteria(120);

        Optional<Allocation> allocations = allocationService.findAllocations(searchCriteria);

        //then
        assertThat(allocations.isPresent()).isFalse();
    }

    @Test
    public void shouldFindAllocationSupplyPortMatch() throws Exception {
        //given
        supply.getDetails().setSupplyBy(SupplyBy.PORT);
        supply.getPort().setLocationId(304030);
        forecast.getDetails().getPortOfLoad().setLocationId(0);
        AllocationSearchCriteria searchCriteria = createSearchCriteria(5);

        //when
        Optional<Allocation> allocations = allocationService.findAllocations(searchCriteria);

        //then
        assertThat(allocations.isPresent()).isTrue();
    }

    @Test
    public void shouldNotFindAllocationSupplyPortMatch() throws Exception {
        //given
        supply.getDetails().setSupplyBy(SupplyBy.PORT);
        supply.getPort().setLocationId(304031);
        forecast.getDetails().getPortOfLoad().setLocationId(0);
        AllocationSearchCriteria searchCriteria = createSearchCriteria(5);

        //when
        Optional<Allocation> allocations = allocationService.findAllocations(searchCriteria);

        //then
        assertThat(allocations.isPresent()).isFalse();
    }

    @Test
    public void shouldFindAllocationForecastPortMatch() throws Exception {
        //given
        supply.getDetails().setSupplyBy(SupplyBy.SERVICE);
        supply.getPort().setLocationId(304031);
        forecast.getDetails().getPortOfLoad().setLocationId(304030);
        AllocationSearchCriteria searchCriteria = createSearchCriteria(5);

        //when
        Optional<Allocation> allocations = allocationService.findAllocations(searchCriteria);

        //then
        assertThat(allocations.isPresent()).isTrue();
    }

    @Test
    public void shouldNotFindAllocationForecastPortMatch() throws Exception {
        //given
        supply.getDetails().setSupplyBy(SupplyBy.SERVICE);
        supply.getPort().setLocationId(304031);
        forecast.getDetails().getPortOfLoad().setLocationId(304031);
        AllocationSearchCriteria searchCriteria = createSearchCriteria(5);

        //when
        Optional<Allocation> allocations = allocationService.findAllocations(searchCriteria);

        //then
        assertThat(allocations.isPresent()).isFalse();
    }

    @Test
    public void shouldFindAllocationConsigneeMatch() throws Exception {
        //given
        forecast.getDetails().setCustomerParticipantId(216);

        AllocationSearchCriteria searchCriteria = createSearchCriteria(5);

        //when
        Optional<Allocation> allocations = allocationService.findAllocations(searchCriteria);

        //then
        assertThat(allocations.isPresent()).isTrue();
    }

    @Test
    public void shouldFindAllocationConsignorMatch() throws Exception {
        //given
        forecast.getDetails().setCustomerParticipantId(333);

        AllocationSearchCriteria searchCriteria = createSearchCriteria(5);

        //when
        Optional<Allocation> allocations = allocationService.findAllocations(searchCriteria);

        //then
        assertThat(allocations.isPresent()).isTrue();
    }

    @Test
    public void shouldNotFindAllocationCustomerMatch() throws Exception {
        //given
        forecast.getDetails().setCustomerParticipantId(123);

        AllocationSearchCriteria searchCriteria = createSearchCriteria(5);

        //when
        Optional<Allocation> allocations = allocationService.findAllocations(searchCriteria);

        //then
        assertThat(allocations.isPresent()).isFalse();
    }

    private String getFileContents(String fileName) {
        try {
            URI fileLocation = this.getClass().getClassLoader().getResource(fileName).toURI();
            return java.nio.file.Files.lines(Paths.get(fileLocation)).collect(
                    Collectors.joining());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }
}
