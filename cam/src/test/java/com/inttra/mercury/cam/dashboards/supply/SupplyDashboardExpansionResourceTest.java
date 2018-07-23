package com.inttra.mercury.cam.dashboards.supply;

import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.tenant.TenantContextFactory;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.SecurityContext;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class SupplyDashboardExpansionResourceTest {
    private SupplyDashboardExpansionService dashboardExpansionService;
    private TenantContextFactory tenantContextFactory;
    private SupplyDashboardExpansionResource resource;

    @Before
    public void setUp() {
        dashboardExpansionService = mock(SupplyDashboardExpansionService.class);
        tenantContextFactory = mock(TenantContextFactory.class);
        resource = new SupplyDashboardExpansionResource(dashboardExpansionService, tenantContextFactory);
    }

    @Test
    public void shouldTriggerService() {
        //given
        SecurityContext context = mock(SecurityContext.class);
        TenantContext tenantContext = mock(TenantContext.class);
        given(tenantContextFactory.from(any())).willReturn(tenantContext);

        //when
        resource.getSupplyDashboardExpansion(context, 201833, "AS-AF", RateType.FAK, 317);

        //then
        verify(tenantContextFactory).from(any());
        verify(dashboardExpansionService).getExpansion(tenantContext, YearAndWeek.valueOf(201833),
                new SupplyDashboardFilter("AS-AF", RateType.FAK, 317));
    }

    @Test
    public void shouldThrowBadRequest() {
        //given
        SecurityContext context = mock(SecurityContext.class);
        TenantContext tenantContext = mock(TenantContext.class);
        given(tenantContextFactory.from(any())).willThrow(NetworkParticipantNotFoundException.class);

        //when/then
        assertThatThrownBy(() -> resource.getSupplyDashboardExpansion(context, 201833, "AS-AF", RateType.FAK, 317))
                .isInstanceOf(WebApplicationException.class);
    }
}