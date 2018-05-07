package com.inttra.mercury.cfast.dashboards.carrier.resource;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cfast.dashboards.carrier.service.CarrierDetailsService;
import com.inttra.mercury.cfast.dashboards.carrier.service.CarrierSummaryService;
import com.inttra.mercury.cfast.dashboards.core.MutableClock;
import com.inttra.mercury.cfast.dashboards.core.allocation.LightAllocation;
import com.inttra.mercury.cfast.dashboards.core.allocation.LightAllocationService;
import com.inttra.mercury.cfast.dashboards.core.contract.LightContract;
import com.inttra.mercury.cfast.dashboards.core.contract.LightContractService;
import com.inttra.mercury.cfast.dashboards.core.supply.LightSupply;
import com.inttra.mercury.cfast.dashboards.core.supply.LightSupplyService;
import com.inttra.mercury.cfast.networkclients.participant.CachingCompanyToParticipantResolver;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.cfast.dashboards.carrier.resource.TestUtil.executeRequest;
import static com.inttra.mercury.cfast.dashboards.carrier.resource.TestUtil.fromJson;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class CarrierDashboardResourceTest {
    private static final int GLOBAL_PARTICIPANT_ID = 123;
    private static final int COMPANY_ID = 452;

    private CachingCompanyToParticipantResolver cachingCompanyToParticipantResolver = Mockito.mock(CachingCompanyToParticipantResolver.class);

    private CarrierSummaryService carrierSummaryService = Mockito.mock(CarrierSummaryService.class);
    private CarrierDetailsService carrierDetailsService = Mockito.mock(CarrierDetailsService.class);

    private LightSupplyService lightSupplyService = Mockito.mock(LightSupplyService.class);

    private LightAllocationService lightAllocationService = Mockito.mock(LightAllocationService.class);

    private LightContractService lightContractService = Mockito.mock(LightContractService.class);

    private Clock clock = new MutableClock(Clock.fixed(Instant.parse("2017-10-09T10:15:30.00Z"), ZoneOffset.UTC));

    private CarrierDashboardResource carrierDashboardResource =
            new CarrierDashboardResource(carrierSummaryService, carrierDetailsService, cachingCompanyToParticipantResolver,
                    lightSupplyService, lightAllocationService, lightContractService, clock);

    @Rule
    public final ResourceTestRule resource = ResourceTestRule.builder()
            .setTestContainerFactory(SocketUtils.createTestContainerFactory())
            .addProvider(new AuthValueFactoryProvider.Binder<>(User.class))
            .addProvider(new OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator(credentials -> Optional.of(createUser()))
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addResource(carrierDashboardResource)
            .build();

    @Before
    public void beforeEach() {
        given(cachingCompanyToParticipantResolver.getGlobalParticipantId(eq(COMPANY_ID))).willReturn(GLOBAL_PARTICIPANT_ID);
    }

    @Test
    public void shouldGetSupplies() {
        //given
        final int carrierId = 123;
        final String contractId = "456";
        final String tradeLane = "AS-AF";

        final LightContract contract = createLightContract(contractId, carrierId);
        given(lightContractService.getContractBy(eq(contractId)))
                .willReturn(Optional.of(contract));

        final LightSupply supply = createLightSupply("1", carrierId, contractId, tradeLane);
        given(lightSupplyService.getSuppliesBy(eq(GLOBAL_PARTICIPANT_ID), eq(carrierId), eq(contractId), isNull(), isNull()))
                .willReturn(Collections.singletonList(supply));

        //when
        final HttpResponse response = executeRequest(() ->
                resource.target("/carriers/" + carrierId + "/" + contractId)
                        .request()
                        .header("Authorization", "Bearer TOKEN")
                        .get()
        );

        //then
        List<LightSupply> returnedSupplies = fromJson(response.getBody(), new TypeReference<List<LightSupply>>() {});
        assertThat(returnedSupplies).containsExactly(supply);
    }

    @Test
    public void shouldNotGetSuppliesIfNoContractMatches() {
        //given
        final int carrierId = 123;
        final String contractId = "456";
        given(lightContractService.getContractBy(any())).willReturn(Optional.empty());

        //when
        final HttpResponse response = executeRequest(() ->
                resource.target("/carriers/" + carrierId + "/" + contractId)
                .request()
                .header("Authorization", "Bearer TOKEN")
                .get()
        );

        //then
        assertThat(response.getStatus()).isEqualTo(404);
    }

    @Test
    public void shouldGetAllocations() {
        //given
        final int carrierId = 123;
        final String contractId = "456";
        final String tradeLane = "AS-AF";
        final String supplyId = "852";

        final LightAllocation allocation = createLightAllocation("1", supplyId);
        given(lightAllocationService.getAllocationsBySupply(eq(GLOBAL_PARTICIPANT_ID), eq(supplyId)))
                .willReturn(Collections.singletonList(allocation));

        final LightSupply supply = createLightSupply("1", carrierId, contractId, tradeLane);
        given(lightSupplyService.getSupplyBy(eq(GLOBAL_PARTICIPANT_ID), eq(carrierId), eq(contractId), isNull()))
                .willReturn(Optional.of(supply));

        //when
        final HttpResponse response = executeRequest(() ->
                resource.target("/carriers/" + carrierId + "/" + contractId + "/" + supplyId)
                        .request()
                        .header("Authorization", "Bearer TOKEN")
                        .get()
        );

        //then
        List<LightAllocation> returnedAllocations = fromJson(response.getBody(), new TypeReference<List<LightAllocation>>() {});
        assertThat(returnedAllocations).containsExactly(allocation);
    }

    @Test
    public void shouldNotGetAllocationsIfNoSupplyMatches() {
        //given
        final int carrierId = 123;
        final String contractId = "456";
        final String supplyId = "852";
        given(lightSupplyService.getSupplyBy(eq(GLOBAL_PARTICIPANT_ID), eq(carrierId), eq(contractId), isNull()))
                .willReturn(Optional.empty());

        //when
        final HttpResponse response = executeRequest(() ->
                resource.target("/carriers/" + carrierId + "/" + contractId + "/" + supplyId)
                        .request()
                        .header("Authorization", "Bearer TOKEN")
                        .get()
        );

        //then
        assertThat(response.getStatus()).isEqualTo(404);
    }

    @Test
    public void shouldFailWhenGivenServiceIdWithoutCarrierId() {
        //when
        final HttpResponse response = executeRequest(() ->
                resource.target("/carriers")
                        .queryParam("serviceId", 123)
                        .request()
                        .header("Authorization", "Bearer TOKEN")
                        .get());

        //then
        assertThat(response.getStatus()).isEqualTo(400);
    }

    private LightSupply createLightSupply(String supplyId, int carrierId, String contractId, String tradeLane) {
        return LightSupply.builder()
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .uniqueId(supplyId)
                .carrierParticipantId(carrierId)
                .contractId(contractId)
                .tradeLane(tradeLane)
                .build();
    }

    private LightAllocation createLightAllocation(String allocationId, String supplyId) {
        return LightAllocation.builder()
                .allocationId(allocationId)
                .supplyId(supplyId)
                .build();
    }

    private LightContract createLightContract(String uniqueId, int carrierId) {
        return LightContract.builder()
                .carrierParticipantId(carrierId)
                .uniqueId(uniqueId)
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .build();
    }

    private User createUser() {
        return User.builder()
                .loginName("test@inttra.com")
                .firstName("Somename")
                .surName("Somelastname")
                .companyId(COMPANY_ID)
                .networkParticipantId(GLOBAL_PARTICIPANT_ID)
                .build();
    }
}
