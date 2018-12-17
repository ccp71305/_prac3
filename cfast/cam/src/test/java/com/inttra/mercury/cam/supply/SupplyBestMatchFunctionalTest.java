package com.inttra.mercury.cam.supply;

import com.inttra.atlantida.id.RandomIdFactory;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.HttpResponse;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.core.SocketUtils;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.supply.model.MatchedSupply;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import com.inttra.mercury.cam.supply.resources.SupplyBestMatchResource;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.junit.Rule;
import org.junit.Test;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.cam.CarrierServiceResourceStubs.MAERSK_PARTICIPANT_ID;
import static com.inttra.mercury.cam.CarrierServiceResourceStubs.MAERSK_SERVICE_ID;
import static com.inttra.mercury.cam.CarrierServiceResourceStubs.MAERSK_TRADE_LANE;
import static com.inttra.mercury.cam.NetworkParticipantResourceStubs.GLOBAL_PARTICIPANT_ID;
import static com.inttra.mercury.cam.TestUtil.executeRequest;
import static com.inttra.mercury.cam.TestUtil.fromJson;
import static com.inttra.mercury.cam.TestUtil.prettify;
import static com.inttra.mercury.cam.TestUtil.readFile;
import static com.inttra.mercury.cam.TestUtil.toJson;
import static com.inttra.mercury.cam.TestUtil.toTree;
import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;

public class SupplyBestMatchFunctionalTest extends TestDataContext {

    private static String CONTRACT_ID = "119|1CONTRACT112|17178|17543";

    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .setTestContainerFactory(SocketUtils.createTestContainerFactory())
            .addProvider(new AuthValueFactoryProvider.Binder<>(User.class))
            .addProvider(new OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator(credentials -> Optional.of(user))
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addResource(injector.getInstance(SupplyBestMatchResource.class))
            .build();

    @Test
    public void shouldReturnSuppliesMatchedByCustomerPreferences() throws Exception {
        // given
        String expectedResponse = readFile("best_matched_supplies_response.json", getClass());

        String forecastId = forecastDao.save(createForecast(
                createPreference(RateType.NAC, MAERSK_SERVICE_ID, MAERSK_PARTICIPANT_ID, CONTRACT_ID),
                createPreference(RateType.FAK, MAERSK_SERVICE_ID, MAERSK_PARTICIPANT_ID, null)
        )).getUniqueId();

        supplyDao.saveAll(asList(
                createSupply(RateType.FAK, MAERSK_SERVICE_ID, MAERSK_PARTICIPANT_ID, null),
                createSupply(RateType.NAC, MAERSK_SERVICE_ID, MAERSK_PARTICIPANT_ID, CONTRACT_ID)
        ));

        //when
        HttpResponse response = executeRequest(() -> resources.target("/supplies/best-match")
                .queryParam("forecastUniqueId", forecastId).request()
                .header("Authorization", "Bearer TOKEN")
                .get());

        //then
        assertThat(response.getStatus()).isEqualTo(200);

        MatchedSupply actual = fromJson(response.getBody(), MatchedSupply.class);
        actual = ignoreUniqueIds(actual);
        assertThat(toTree(toJson(actual))).isEqualTo(toTree(expectedResponse));
    }

    private Supply createSupply(RateType rateType, Integer serviceId, Integer carrierId, String contractId) {
        Supply supply = new Supply();
        supply.setUniqueId(new RandomIdFactory().get());
        supply.setDetails(new SupplyDetails());

        supply.setYearAndWeek(YEARANDWEEK);
        supply.setGlobalParticipantId(GLOBAL_PARTICIPANT_ID);
        supply.setRateType(rateType);
        supply.getDetails().setServiceId(serviceId);
        supply.getDetails().setContractId(contractId);
        supply.getDetails().setCarrierParticipantId(carrierId);
        supply.getDetails().setTradeLane(MAERSK_TRADE_LANE);

        return supply;
    }

    private AllocationPreference createPreference(RateType rateType, Integer serviceId, Integer carrierId, String contractId) {
        AllocationPreference preference = new AllocationPreference();
        preference.setRateType(rateType);
        preference.setServiceId(serviceId);
        preference.setContractId(contractId);
        preference.setCarrierParticipantId(carrierId);
        return preference;
    }

    private Forecast createForecast(AllocationPreference... preferences) {
        Forecast forecast = new Forecast();
        forecast.setUniqueId(new RandomIdFactory().get());
        forecast.setYearAndWeek(YEARANDWEEK);
        forecast.setGlobalParticipantId(GLOBAL_PARTICIPANT_ID);
        Seaport seaport1 = Seaport.builder()
                .locationId(1)
                .build();
        List<AllocationPreference> allocationPreferences = asList(preferences);
        forecast.setDetails(ForecastDetails.builder()
                .portOfLoad(seaport1)
                .allocationPreferences(allocationPreferences)
                .build());
        return forecast;
    }

    private MatchedSupply ignoreUniqueIds(MatchedSupply actual) {
        actual.getAllocationPreferenceMatches().stream()
                .flatMap(Collection::stream)
                .forEach(supply -> supply.setUniqueId("$IGNORED$"));
        return actual;
    }
}
