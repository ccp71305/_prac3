package com.inttra.mercury.cam.supply;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.HttpResponse;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.SocketUtils;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.MqcType;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.excel.ImportResult;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import com.inttra.mercury.cam.supply.resources.SupplyResource;
import com.inttra.mercury.cam.supply.service.SupplyService;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.junit.Rule;
import org.junit.Test;

import javax.ws.rs.client.Entity;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.inttra.mercury.cam.CarrierServiceResourceStubs.MAERSK_PARTICIPANT_ID;
import static com.inttra.mercury.cam.CarrierServiceResourceStubs.MAERSK_SERVICE_ID;
import static com.inttra.mercury.cam.NetworkParticipantResourceStubs.GLOBAL_PARTICIPANT_ID;
import static com.inttra.mercury.cam.TestUtil.executeRequest;
import static com.inttra.mercury.cam.TestUtil.fromJson;
import static com.inttra.mercury.cam.TestUtil.prettify;
import static com.inttra.mercury.cam.TestUtil.readFile;
import static com.inttra.mercury.cam.TestUtil.toJson;
import static com.inttra.mercury.cam.TestUtil.toTree;
import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.assertThat;

public class SupplyFunctionalTest extends TestDataContext {

    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .setTestContainerFactory(SocketUtils.createTestContainerFactory())
            .addProvider(new AuthValueFactoryProvider.Binder<>(User.class))
            .addProvider(new OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator(credentials -> Optional.of(user))
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addResource(injector.getInstance(SupplyResource.class))
            .build();

    private SupplyService supplyService = injector.getInstance(SupplyService.class);

    public static final String TEST_COMMENTS = "Süd is good comment.";
    public static final String TEST_FORECAST_ID_1 = "test_forecast_id_1";
    public static final String TEST_FORECAST_ID_2 = "test_forecast_id_2";

    @Test
    public void shouldStoreSupplies() throws Exception {
        // given
        contractDao.save(createContract());

        String request = readFile("post_supply_by_port_request.json", getClass());
        String expectedResponse = readFile("post_supply_by_port_response.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/supplies").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(200);

        List<Supply> actual = fromJson(response.getBody(), new TypeReference<List<Supply>>() {
        });

        actual = ignoreUniqueIds(actual);
        assertThat(toTree(toJson(actual))).isEqualTo(toTree(expectedResponse));
    }

    @Test
    public void shouldFailUpdateSupply() throws Exception {
        // given
        Supply newSupply = createNewSupply();
        Supply savedSupply = supplyService.save(newSupply);

        allocationDao.save(Allocation.builder()
                .forecastId(TEST_FORECAST_ID_1)
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .yearAndWeek(YEARANDWEEK)
                .supplyId(savedSupply.getUniqueId())
                .quantity(64)
                .build());
        allocationDao.save(Allocation.builder()
                .forecastId(TEST_FORECAST_ID_2)
                .supplyId(savedSupply.getUniqueId())
                .quantity(65)
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .yearAndWeek(YEARANDWEEK)
                .build());

        String request = readFile("put_supply_request.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/supplies/{supplyId}")
                .resolveTemplate("supplyId", newSupply.getUniqueId())
                .request()
                .header("Authorization", "Bearer TOKEN")
                .put(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(400);
    }

    @Test
    public void shouldUpdateSupply() throws Exception {
        // given
        contractDao.save(createContract());
        Supply newSupply = createNewSupply();
        supplyService.save(newSupply);

        clock.offset(Duration.ofDays(1));

        String request = readFile("put_supply_request.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/supplies/{supplyId}")
                .resolveTemplate("supplyId", newSupply.getUniqueId())
                .request()
                .header("Authorization", "Bearer TOKEN")
                .put(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(200);

        Supply actual = fromJson(response.getBody(), Supply.class);

        assertThat(actual.getUniqueId()).isEqualTo(newSupply.getUniqueId());
        assertThat(actual.getTeuQuantity()).isEqualTo(128);
        assertThat(actual.getVersion()).isEqualTo(newSupply.getVersion() + 1);

        Audit audit = actual.getAudit();
        assertThat(audit.getLastModifiedDateUtc())
                .isAfter(audit.getCreatedDateUtc());
    }

    @Test
    public void shouldFailUpdateSupplyWithInvalidQty() throws Exception {
        // given
        Supply supply = Supply.builder().teuQuantity(10000).build();

        //when
        HttpResponse response = executeRequest(() -> {
            return resources.target("/supplies/{supplyId}")
                    .resolveTemplate("supplyId", "hash")
                    .request()
                    .header("Authorization", "Bearer TOKEN")
                    .put(Entity.json(supply));
        });

        //then
        assertThat(response.getStatus()).isEqualTo(422);
    }

    @Test
    public void shouldImportSupplies() throws Exception {
        // given
        Contract contract = Contract.builder()
                .uniqueId("190|123||")
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .carrierParticipantId(MAERSK_PARTICIPANT_ID)
                .contractNumber("123")
                .carrierName("")
                .comments("")
                .commitments(emptyList())
                .associationExists(false)
                .mqcType(MqcType.TERM)
                .build();
        contractDao.save(contract);

        String request = readFile("import/post_import_supplies_request.json", getClass());
        String expectedResponse = readFile("import/post_import_supplies_response.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/supplies/import").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(200);

        ImportResult actual = fromJson(response.getBody(), ImportResult.class);
        assertThat(toJson(actual)).isEqualTo(expectedResponse);

        List<Supply> savedSupplies = supplyDao.findSupplies(GLOBAL_PARTICIPANT_ID,
                YearAndWeek.valueOf(201701), YearAndWeek.valueOf(201852));
        assertThat(savedSupplies).isNotEmpty();

        List<String> commentsList = savedSupplies.stream()
                .map(supply -> supply.getDetails().getComments())
                .collect(Collectors.toList());
        assertThat(commentsList).contains(null, TEST_COMMENTS);
    }

    @Test
    public void shouldFailParseImportSupplies() throws Exception {
        // given
        String request = readFile("import/post_import_parsing_errors_request.json", getClass());
        String expectedResponse = readFile("import/post_import_parsing_errors_response.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/supplies/import").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(422);

        ImportResult actual = fromJson(response.getBody(), ImportResult.class);
        assertThat(toJson(actual)).isEqualTo(expectedResponse);
    }


    private List<Supply> ignoreUniqueIds(List<Supply> supplies) {
        supplies.forEach(f -> f.setUniqueId("$IGNORED$"));
        return supplies;
    }

    private Supply createNewSupply() {
        return Supply.builder()
                .port(new Seaport(1))
                .rateType(RateType.FAK)
                .teuQuantity(100)
                .yearAndWeek(YEARANDWEEK)
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .details(SupplyDetails.builder()
                        .supplyBy(SupplyBy.PORT)
                        .contractId("190|123||")
                        .serviceId(MAERSK_SERVICE_ID)
                        .carrierParticipantId(MAERSK_PARTICIPANT_ID)
                        .tradeLane("AS-AF")
                        .build())
                .build();
    }
}
