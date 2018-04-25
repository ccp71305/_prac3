package com.inttra.mercury.cfast.dashboards.customer.resource;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cfast.dashboards.core.allocation.LightAllocation;
import com.inttra.mercury.cfast.dashboards.core.allocation.LightAllocationService;
import com.inttra.mercury.cfast.dashboards.core.forecast.LightForecast;
import com.inttra.mercury.cfast.dashboards.core.forecast.LightForecastService;
import com.inttra.mercury.cfast.dashboards.customer.model.CustomerSummary;
import com.inttra.mercury.cfast.dashboards.customer.service.CustomerSummaryService;
import com.inttra.mercury.cfast.dashboards.util.TradeLane;
import com.inttra.mercury.cfast.networkclients.participant.CachingCompanyToParticipantResolver;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.SecurityContext;
import java.util.List;
import java.util.Optional;

import static java.util.Collections.singleton;
import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

@RunWith(MockitoJUnitRunner.class)
public class CustomerDashboardResourceTest {

    private static final int YEAR_WEEK_FROM = 201830;
    private static final int YEAR_WEEK_UNTIL = 201840;
    private static final String TRADE_LANE = "AF-SA";
    private static final int PORT_OF_LOAD = 1;
    private static final int PORT_OF_DISCHARGE = 2;
    private static final String CUSTOMER_KEY = "42";
    public static final int GLOBAL_PARTICIPANT_ID = 119;
    public static final String FORECAST_ID = "abc-xyz";

    @Mock
    private CustomerSummaryService customerSummaryServiceMock;

    @Mock
    private LightForecastService lightForecastServiceMock;

    @Mock
    private LightAllocationService lightAllocationServiceMock;

    @Mock
    private CachingCompanyToParticipantResolver networkParticipantServiceClientMock;

    private CustomerDashboardResource resource;

    private SecurityContext securityContext = mock(SecurityContext.class);

    @Before
    public void setUp() {
        given(securityContext.getUserPrincipal()).willReturn(User.builder().companyId(1000).build());
        given(networkParticipantServiceClientMock.getGlobalParticipantId(1000))
                .willReturn(GLOBAL_PARTICIPANT_ID);
        resource = new CustomerDashboardResource(networkParticipantServiceClientMock, customerSummaryServiceMock, lightForecastServiceMock, lightAllocationServiceMock);
    }

    @Test
    public void shouldRetrieveSummariesFilteredByCustomerKey() {
        //given
        given(customerSummaryServiceMock.getSpecificCustomerSummaries(eq(GLOBAL_PARTICIPANT_ID), anyInt(), anyInt(), any(TradeLane.class), anySet(), anySet(), anySet()))
                .willReturn(singletonList(CustomerSummary.builder().build()));
        //when
        List<CustomerSummary> customerSummaries = resource.getSelectedCustomersSummaries(securityContext, YEAR_WEEK_FROM, YEAR_WEEK_UNTIL, TRADE_LANE, singleton(PORT_OF_LOAD), singleton(PORT_OF_DISCHARGE), singleton(CUSTOMER_KEY));

        //then
        assertThat(customerSummaries).isNotEmpty();
    }

    @Test
    public void shouldRetrieveLimitedSummariesIfNoCustomerKeysSpecified() {
        //given
        given(customerSummaryServiceMock.getTopLoadedCustomerSummaries(eq(GLOBAL_PARTICIPANT_ID), anyInt(), anyInt(), any(TradeLane.class), anySet(), anySet(), anyInt()))
                .willReturn(singletonList(CustomerSummary.builder().build()));
        //when
        List<CustomerSummary> customerSummaries = resource.getCustomerTopSummaries(securityContext, YEAR_WEEK_FROM, YEAR_WEEK_UNTIL, TRADE_LANE, singleton(PORT_OF_LOAD), singleton(PORT_OF_DISCHARGE), 30);

        //then
        assertThat(customerSummaries).isNotEmpty();
    }

    @Test
    public void shouldRetrieveForecastsByCustomerAndWeek() {
        //given
        given(lightForecastServiceMock.getForecastsBy(eq(GLOBAL_PARTICIPANT_ID), eq(CUSTOMER_KEY), anyInt(), any(TradeLane.class), anySet(), anySet()))
                .willReturn(singletonList(LightForecast.builder().build()));
        //when
        List<LightForecast> forecasts = resource.getCustomerForecastsForWeek(securityContext, CUSTOMER_KEY,
                YEAR_WEEK_FROM, TRADE_LANE, singleton(PORT_OF_LOAD), singleton(PORT_OF_DISCHARGE));

        //then
        assertThat(forecasts).isNotEmpty();
    }

    @Test
    public void shouldRetrieveForecastAllocationsByCustomerAndWeek() {
        //given
        given(lightForecastServiceMock.getForecastById(eq(GLOBAL_PARTICIPANT_ID), eq(FORECAST_ID)))
                .willReturn(Optional.of(LightForecast.builder()
                        .yearAndWeek(YEAR_WEEK_FROM)
                        .customerKey(CUSTOMER_KEY)
                        .build()));
        given(lightAllocationServiceMock.getAllocationsByForecast(eq(GLOBAL_PARTICIPANT_ID), eq(FORECAST_ID)))
                .willReturn(singletonList(LightAllocation.builder().build()));
        //when
        List<LightAllocation> allocations = resource.getCustomerForecastAllocations(securityContext, CUSTOMER_KEY,
                YEAR_WEEK_FROM, FORECAST_ID);

        //then
        assertThat(allocations).isNotEmpty();
    }

    @Test
    public void shouldReturn404IfForecastDoesNotMatchWeekOrCustomer() {
        //given
        given(lightForecastServiceMock.getForecastById(eq(GLOBAL_PARTICIPANT_ID), eq(FORECAST_ID)))
                .willReturn(Optional.of(LightForecast.builder().build()));

        //when/then
        assertThatThrownBy(() -> resource.getCustomerForecastAllocations(securityContext, CUSTOMER_KEY, YEAR_WEEK_FROM, FORECAST_ID))
                .isInstanceOf(WebApplicationException.class)
                .hasMessage("HTTP 404 Not Found");
    }
}