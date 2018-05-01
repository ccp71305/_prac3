package com.inttra.mercury.cfast.dashboards.customer.resource;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cfast.dashboards.TestFixture;
import com.inttra.mercury.cfast.dashboards.carrier.resource.HttpResponse;
import com.inttra.mercury.cfast.dashboards.carrier.resource.SocketUtils;
import com.inttra.mercury.cfast.dashboards.customer.model.CustomerSummary;
import com.inttra.mercury.cfast.dashboards.customer.model.CustomerWeeklySummary;
import com.inttra.mercury.cfast.ddbmodel.Allocation;
import com.inttra.mercury.cfast.ddbmodel.Audit;
import com.inttra.mercury.cfast.ddbmodel.Forecast;
import com.inttra.mercury.cfast.ddbmodel.ForecastDetails;
import com.inttra.mercury.cfast.ddbmodel.Seaport;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.junit.Rule;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static com.inttra.mercury.cfast.dashboards.carrier.resource.TestUtil.executeRequest;
import static com.inttra.mercury.cfast.dashboards.carrier.resource.TestUtil.toJson;
import static java.util.Arrays.asList;
import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;

public class CustomerDashboardFunctionalTest extends TestFixture {

    private static final LocalDateTime CURRENT_DATE_TIME = LocalDateTime.parse("2018-04-18T10:15:30.00");

    private static final String CUSTOMER_KEY_1 = "customer1";
    private static final String CUSTOMER_KEY_2 = "customer2";
    private static final String CUSTOMER_KEY_3 = "customer3";
    private static final int POL_LOCATION_ID = 1;
    private static final int POD_LOCATION_ID = 2;
    private static final int YEAR_AND_WEEK_1 = 201801;
    private static final int YEAR_AND_WEEK_2 = 201802;
    private static final int YEAR_AND_WEEK_3 = 201803;

    private static final Seaport ARMENIA_SEAPORT = Seaport.builder()
            .locationId(POL_LOCATION_ID).countryId(1850).continent("AS")
            .build();

    private static final Seaport ANGOLA_SEAPORT = Seaport.builder()
            .locationId(POD_LOCATION_ID).countryId(1851).continent("AF")
            .build();

    @Rule
    public final ResourceTestRule resource = ResourceTestRule.builder()
            .setTestContainerFactory(SocketUtils.createTestContainerFactory())
            .addProvider(new AuthValueFactoryProvider.Binder<>(User.class))
            .addProvider(new OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator(credentials -> Optional.of(user))
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addResource(injector.getInstance(CustomerDashboardResource.class))
            .build();

    @Test
    public void shouldReturnSelectedCustomerSummaries() {
        //given
        Forecast forecast = createForecast(ARMENIA_SEAPORT, ANGOLA_SEAPORT, CUSTOMER_KEY_1,
                YEAR_AND_WEEK_1, 5);

        mapper.save(forecast);
        mapper.batchSave(
                createAllocation(forecast, 1.5, 1),
                createAllocation(forecast, 1.0, 1));

        streamingStarter.start();

        //when
        HttpResponse response = executeRequest(() -> resource.target("/customers")
                .queryParam("yearWeekFrom", YEAR_AND_WEEK_1)
                .queryParam("yearWeekUntil", YEAR_AND_WEEK_2)
                .queryParam("tradeLane", "AS-AF")
                .queryParam("portOfLoad", POL_LOCATION_ID)
                .queryParam("portOfDischarge", POD_LOCATION_ID)
                .queryParam("customerKey", CUSTOMER_KEY_1)
                .request()
                .header("Authorization", "Bearer TOKEN")
                .get());

        //then
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(response.getBody()).isEqualTo(toJson(
                singletonList(CustomerSummary.builder()
                        .customerId(CUSTOMER_KEY_1)
                        .forecastedTeu(5.0)
                        .bookedTeu(2)
                        .fulfilledTeu(2)
                        .fulfilledPercentage(40.0)
                        .bookedPercentage(40.0)
                        .build())
        ));
    }

    @Test
    public void shouldReturnTopLoadedCustomerSummaries() {
        //given
        mapper.batchSave(
                createForecast(ARMENIA_SEAPORT, ANGOLA_SEAPORT, CUSTOMER_KEY_1, YEAR_AND_WEEK_1, 15),
                createForecast(ARMENIA_SEAPORT, ANGOLA_SEAPORT, CUSTOMER_KEY_2, YEAR_AND_WEEK_1, 10),
                createForecast(ARMENIA_SEAPORT, ANGOLA_SEAPORT, CUSTOMER_KEY_3, YEAR_AND_WEEK_1, 20));

        streamingStarter.start();

        //when
        HttpResponse response = executeRequest(() -> resource.target("/customers/top")
                .queryParam("yearWeekFrom", YEAR_AND_WEEK_1)
                .queryParam("yearWeekUntil", YEAR_AND_WEEK_2)
                .queryParam("tradeLane", "AS-AF")
                .queryParam("portOfLoad", POL_LOCATION_ID)
                .queryParam("portOfDischarge", POD_LOCATION_ID)
                .queryParam("limit", 2)
                .request()
                .header("Authorization", "Bearer TOKEN")
                .get());

        //then
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(response.getBody()).isEqualTo(toJson(
                asList(
                        CustomerSummary.builder()
                                .customerId(CUSTOMER_KEY_3)
                                .forecastedTeu(20.0)
                                .bookedTeu(0)
                                .fulfilledTeu(0)
                                .fulfilledPercentage(0.0)
                                .bookedPercentage(0.0)
                                .build(),
                        CustomerSummary.builder()
                                .customerId(CUSTOMER_KEY_1)
                                .forecastedTeu(15.0)
                                .bookedTeu(0)
                                .fulfilledTeu(0)
                                .fulfilledPercentage(0.0)
                                .bookedPercentage(0.0)
                                .build()
                )
        ));
    }

    @Test
    public void shouldReturnWeeklySummariesForSingleCustomer() {
        //given: two weeks for 1 customer, expect 2 weekly summaries
        //given
        Forecast forecast1 = createForecast(ARMENIA_SEAPORT, ANGOLA_SEAPORT, CUSTOMER_KEY_1,
                YEAR_AND_WEEK_1, 1);
        Forecast forecast2 = createForecast(ARMENIA_SEAPORT, ANGOLA_SEAPORT, CUSTOMER_KEY_1,
                YEAR_AND_WEEK_2, 1);
        Forecast forecast3 = createForecast(ARMENIA_SEAPORT, ANGOLA_SEAPORT, CUSTOMER_KEY_1,
                YEAR_AND_WEEK_3, 1);

        mapper.batchSave(forecast1, forecast2, forecast3);
        mapper.batchSave(
                createAllocation(forecast1, 1, 1),
                createAllocation(forecast2, 1, 1),
                createAllocation(forecast3, 1, 1));

        streamingStarter.start();

        //when
        HttpResponse response = executeRequest(() -> resource.target("/customers/details/")
                .path(CUSTOMER_KEY_1)
                .queryParam("yearWeekFrom", YEAR_AND_WEEK_1)
                .queryParam("yearWeekUntil", YEAR_AND_WEEK_2)
                .queryParam("tradeLane", "AS-AF")
                .queryParam("portOfLoad", POL_LOCATION_ID)
                .queryParam("portOfDischarge", POD_LOCATION_ID)
                .request()
                .header("Authorization", "Bearer TOKEN")
                .get());

        //then
        assertThat(response.getStatus()).isEqualTo(200);

        assertThat(response.getBody()).isEqualTo(toJson(
                asList(
                        CustomerWeeklySummary.builder()
                                .yearAndWeek(YEAR_AND_WEEK_1)
                                .forecastedTeu(1.0)
                                .fulfilledTeu(1)
                                .bookedTeu(1)
                                .fulfilledPercentage(100.0)
                                .bookedPercentage(100.0)
                                .build(),
                        CustomerWeeklySummary.builder()
                                .yearAndWeek(YEAR_AND_WEEK_2)
                                .forecastedTeu(1.0)
                                .fulfilledTeu(1)
                                .bookedTeu(1)
                                .fulfilledPercentage(100.0)
                                .bookedPercentage(100.0)
                                .build())
        ));
    }

    private Allocation createAllocation(Forecast forecast, double bookedTeu, int quantity) {
        String allocationId = UUID.randomUUID().toString();
        return Allocation.builder()
                .allocationId(allocationId)
                .yearAndWeek(forecast.getYearAndWeek())
                .globalParticipantId(forecast.getGlobalParticipantId())
                .forecastId(forecast.getUniqueId())
                .supplyId(UUID.randomUUID().toString())
                .bookedTeu(bookedTeu)
                .quantity(quantity)
                .audit(Audit.builder()
                        .createdDateUtc(CURRENT_DATE_TIME)
                        .lastModifiedDateUtc(CURRENT_DATE_TIME).build())
                .distinguishedName(Forecast.ALLOCATION_ENTITY_TYPE + "_" + allocationId)
                .build();
    }

    private Forecast createForecast(Seaport polSeaport, Seaport podSeaport, String customerKey, int yearAndWeek, float teuQuantity) {

        ForecastDetails forecastDetails = ForecastDetails.builder()
                .portOfLoad(polSeaport)
                .portOfDischarge(podSeaport)
                .customerKey(customerKey).build();

        return Forecast.builder()
                .yearAndWeek(yearAndWeek)
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .details(forecastDetails)
                .distinguishedName(Forecast.MAIN_ENTITY_TYPE)
                .teuQuantity(teuQuantity)
                .build();
    }
}
