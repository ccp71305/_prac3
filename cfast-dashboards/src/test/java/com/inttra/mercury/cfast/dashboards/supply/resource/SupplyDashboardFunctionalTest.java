package com.inttra.mercury.cfast.dashboards.supply.resource;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cfast.dashboards.TestFixture;
import com.inttra.mercury.cfast.dashboards.carrier.resource.HttpResponse;
import com.inttra.mercury.cfast.dashboards.carrier.resource.SocketUtils;
import com.inttra.mercury.cfast.ddbmodel.RateType;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.junit.Rule;
import org.junit.Test;

import java.util.Optional;

import static com.inttra.mercury.cfast.dashboards.carrier.resource.TestUtil.executeRequest;
import static org.assertj.core.api.Assertions.assertThat;

public class SupplyDashboardFunctionalTest extends TestFixture {
    private static final int YEAR_WEEK_1 = 201801;
    private static final String TRADE_LANE_EU_NA = "EU-NA";

    @Rule
    public final ResourceTestRule resource = ResourceTestRule.builder()
            .setTestContainerFactory(SocketUtils.createTestContainerFactory())
            .addProvider(new AuthValueFactoryProvider.Binder<>(User.class))
            .addProvider(new OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator(credentials -> Optional.of(user))
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addResource(injector.getInstance(SupplyDashboardResource.class))
            .build();

    @Test
    public void shouldReturnValidSupplySummaryDashboard() {
        //given

        //when
        HttpResponse response = executeRequest(() -> resource.target("/supplies")
                .queryParam("yearWeek", YEAR_WEEK_1)
                .queryParam("tradeLane", TRADE_LANE_EU_NA)
                .queryParam("rateType", RateType.FAK)
                .request()
                .header("Authorization", "Bearer TOKEN")
                .get()
        );

        //then
        assertThat(response.getStatus()).isEqualTo(200);
    }
}
