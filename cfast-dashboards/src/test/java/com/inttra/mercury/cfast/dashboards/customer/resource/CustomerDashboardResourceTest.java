package com.inttra.mercury.cfast.dashboards.customer.resource;

import com.inttra.mercury.auth.model.User;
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

import javax.ws.rs.core.SecurityContext;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static java.util.Collections.singleton;
import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

@RunWith(MockitoJUnitRunner.class)
public class CustomerDashboardResourceTest {

    private static final int YEAR_WEEK_FROM = 302018;
    private static final int YEAR_WEEK_UNTIL = 402018;
    private static final String TRADE_LANE = "AF-SA";
    private static final int PORT_OF_LOAD = 1;
    private static final int PORT_OF_DISCHARGE = 2;
    private static final String CUSTOMER_KEY = "42";
    public static final int GLOBAL_PARTICIPANT_ID = 119;

    @Captor
    private ArgumentCaptor<Integer> weekYearCaptor;

    @Mock
    private CustomerSummaryService customerSummaryServiceMock;

    @Mock
    private CachingCompanyToParticipantResolver networkParticipantServiceClientMock;

    private CustomerDashboardResource resource;

    private SecurityContext securityContext = mock(SecurityContext.class);

    @Before
    public void setUp() {
        given(securityContext.getUserPrincipal()).willReturn(User.builder().companyId(1000).build());
        given(networkParticipantServiceClientMock.getGlobalParticipantId(1000))
                .willReturn(GLOBAL_PARTICIPANT_ID);
        resource = new CustomerDashboardResource(networkParticipantServiceClientMock, customerSummaryServiceMock);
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
}