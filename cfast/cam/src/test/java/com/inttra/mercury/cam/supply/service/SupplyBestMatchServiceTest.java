package com.inttra.mercury.cam.supply.service;

import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.search.SearchResultsSortComparator;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.stubbing.Answer;

import java.util.List;
import java.util.Map;

import static java.util.Arrays.asList;
import static java.util.Collections.singleton;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willAnswer;
import static org.mockito.Mockito.mock;

@RunWith(MockitoJUnitRunner.class)
public class SupplyBestMatchServiceTest {

    private static final Integer YEAR_AND_WEEK_VAL = 201742;
    private static final YearAndWeek YEAR_AND_WEEK = YearAndWeek.valueOf(YEAR_AND_WEEK_VAL);
    private static final Integer PORT_OF_LOAD = 1;

    @Mock
    private SupplyService supplyServiceMock;

    @Mock
    private SearchResultsSortComparator resultsComparatorMock;

    @Mock
    private LocationHelper locationHelperMock;

    @Mock
    private SupplyByPreferenceMatcher supplyMatcherMock;

    @InjectMocks
    private SupplyBestMatchService testInstance;

    private Supply supply1 = createSupply("1");
    private Supply supply2 = createSupply("2");

    private TenantContext tenantContext;

    @Before
    public void setUp() {
        initLocationHelperMock();
        tenantContext = mock(TenantContext.class);
        given(supplyServiceMock.findRange(eq(tenantContext), eq(YEAR_AND_WEEK), eq(YEAR_AND_WEEK))).willReturn(asList(supply2, supply1));
    }

    private void initLocationHelperMock() {
        given(locationHelperMock.getPortOfLoadLocations(any(Forecast.class))).willReturn(singleton(PORT_OF_LOAD));
        given(locationHelperMock.getPortOfLoadLocations(any(Supply.class))).willReturn(singleton(PORT_OF_LOAD));
    }

    @Test
    public void shouldGivePriorityToNarrowPreferences() {
        //given
        AllocationPreference narrowPreference = createAllocationPreference(RateType.NAC);
        AllocationPreference widePreference = createAllocationPreference(RateType.FAK);

        Forecast forecast = createForecast(narrowPreference, widePreference);

        given(supplyMatcherMock.isMatching(narrowPreference, supply1)).willReturn(true);
        given(supplyMatcherMock.isMatching(eq(widePreference), any(Supply.class))).willReturn(true);

        //when
        Map<AllocationPreference, List<Supply>> matchingSupplies = testInstance.findMatchingSupplies(tenantContext, forecast);

        //then
        assertThat(matchingSupplies).containsOnlyKeys(narrowPreference, widePreference);
        assertThat(matchingSupplies.get(narrowPreference)).containsExactly(supply1);
        assertThat(matchingSupplies.get(widePreference)).containsExactly(supply2);
    }

    @Test
    public void shouldFilterByPortOfLoad() {
        //given
        AllocationPreference preference = createAllocationPreference(RateType.FAK);
        Forecast forecast = createForecast(preference);

        given(locationHelperMock.getPortOfLoadLocations(supply2)).willReturn(singleton(42));
        given(supplyMatcherMock.isMatching(any(), any())).willReturn(true);

        //when
        Map<AllocationPreference, List<Supply>> matchingSupplies = testInstance.findMatchingSupplies(tenantContext, forecast);

        //then
        assertThat(matchingSupplies).containsOnlyKeys(preference);
        assertThat(matchingSupplies.get(preference)).containsExactly(supply1);
    }


    @Test
    public void shouldReturnSortedSupplies() {
        //given
        given(supplyMatcherMock.isMatching(any(), any())).willReturn(true);

        willAnswer((Answer<Integer>) invocation -> {
            Supply supply1 = invocation.getArgument(0);
            Supply supply2 = invocation.getArgument(1);
            return supply1.getUniqueId().compareTo(supply2.getUniqueId());
        }).given(resultsComparatorMock).compare(any(Supply.class), any(Supply.class));

        AllocationPreference preference = createAllocationPreference(RateType.FAK);
        Forecast forecast = createForecast(preference);

        //when
        Map<AllocationPreference, List<Supply>> matchingSupplies = testInstance.findMatchingSupplies(tenantContext, forecast);

        //then
        assertThat(matchingSupplies).containsOnlyKeys(preference);
        assertThat(matchingSupplies.get(preference)).containsExactly(supply1, supply2);
    }


    private Supply createSupply(String uniqueId) {
        Supply supply = new Supply();
        supply.setUniqueId(uniqueId);
        return supply;
    }

    private Forecast createForecast(AllocationPreference... preferences) {
        Forecast forecast = new Forecast();
        forecast.setYearAndWeek(YEAR_AND_WEEK_VAL);
        forecast.setDetails(new ForecastDetails());
        forecast.getDetails().setAllocationPreferences(asList(preferences));
        return forecast;
    }

    private AllocationPreference createAllocationPreference(RateType rateType) {
        AllocationPreference preference = new AllocationPreference();
        preference.setRateType(rateType);
        return preference;
    }
}