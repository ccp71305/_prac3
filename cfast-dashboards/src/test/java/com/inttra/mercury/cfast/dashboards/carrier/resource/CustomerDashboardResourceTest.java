package com.inttra.mercury.cfast.dashboards.carrier.resource;

import com.inttra.mercury.cfast.dashboards.customer.model.CustomerSummary;
import com.inttra.mercury.cfast.dashboards.customer.resource.CustomerDashboardResource;
import com.inttra.mercury.cfast.dashboards.customer.service.CustomerSummaryService;
import com.inttra.mercury.cfast.dashboards.util.TradeLane;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static java.util.Collections.emptySet;
import static java.util.Collections.singleton;
import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class CustomerDashboardResourceTest {

    private static final int YEAR_WEEK_FROM = 302018;
    private static final int YEAR_WEEK_UNTIL = 402018;
    private static final String TRADE_LANE = "AF-SA";
    private static final int PORT_OF_LOAD = 1;
    private static final int PORT_OF_DISCHARGE = 2;
    private static final String CUSTOMER_KEY = "42";

    @Captor
    private ArgumentCaptor<Integer> weekYearCaptor;

    @Mock
    private CustomerSummaryService customerSummaryServiceMock;

    private Clock clock = Clock.fixed(Instant.parse("2018-04-18T10:15:30.00Z"), ZoneOffset.UTC);

    private CustomerDashboardResource resource;

    @Before
    public void setUp() {
        resource = new CustomerDashboardResource(customerSummaryServiceMock, clock);
    }

    @Test
    public void shouldRetrieveSummariesFilteredByCustomerKey() {
        //given
        given(customerSummaryServiceMock.getSpecificCustomerSummaries(anyInt(), anyInt(), any(TradeLane.class), anySet(), anySet(), anySet()))
                .willReturn(singletonList(CustomerSummary.builder().build()));
        //when
        List<CustomerSummary> customerSummaries = resource.getCustomerSummaries(YEAR_WEEK_FROM, YEAR_WEEK_UNTIL, TRADE_LANE, singleton(PORT_OF_LOAD), singleton(PORT_OF_DISCHARGE),
                null, singleton(CUSTOMER_KEY));

        //then
        assertThat(customerSummaries).isNotEmpty();
    }

    @Test
    public void shouldRetrieveLimitedSummariesIfNoCustomerKeysSpecified() {
        //given
        given(customerSummaryServiceMock.getTopLoadedCustomerSummaries(anyInt(), anyInt(), any(TradeLane.class), anySet(), anySet(), anyInt()))
                .willReturn(singletonList(CustomerSummary.builder().build()));
        //when
        List<CustomerSummary> customerSummaries = resource.getCustomerSummaries(YEAR_WEEK_FROM, YEAR_WEEK_UNTIL, TRADE_LANE, singleton(PORT_OF_LOAD), singleton(PORT_OF_DISCHARGE),
                30, emptySet());

        //then
        assertThat(customerSummaries).isNotEmpty();
    }

    @Test
    public void shouldFallbackToCurrentYearWeekOnSummariesRequest() {
        //when
        resource.getCustomerSummaries(null, null, TRADE_LANE, singleton(PORT_OF_LOAD), singleton(PORT_OF_DISCHARGE),
                30, emptySet());

        verify(customerSummaryServiceMock).getTopLoadedCustomerSummaries(weekYearCaptor.capture(), weekYearCaptor.capture(),
                any(TradeLane.class), anySet(), anySet(), anyInt());

        //then
        assertThat(weekYearCaptor.getAllValues())
                .hasSize(2)
                .containsOnly(201816);
    }

    @Test
    public void shouldFallbackToCurrentYearWeekOnWeeklySummariesRequest() {
        //when
        resource.getCustomerSummaries(CUSTOMER_KEY, null, null, TRADE_LANE, singleton(PORT_OF_LOAD), singleton(PORT_OF_DISCHARGE));

        verify(customerSummaryServiceMock).getCustomerWeeklySummaries(anyString(),
                weekYearCaptor.capture(), weekYearCaptor.capture(),
                any(TradeLane.class), anySet(), anySet());

        //then
        assertThat(weekYearCaptor.getAllValues())
                .hasSize(2)
                .containsOnly(201816);
    }
}