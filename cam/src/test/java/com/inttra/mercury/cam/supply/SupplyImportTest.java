package com.inttra.mercury.cam.supply;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.HttpResponse;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.SocketUtils;
import com.inttra.mercury.cam.core.model.MqcType;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.excel.ImportResult;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.resources.SupplyResource;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.junit.Rule;
import org.junit.Test;

import javax.ws.rs.client.Entity;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.inttra.mercury.cam.CarrierServiceResourceStubs.MAERSK_PARTICIPANT_ID;
import static com.inttra.mercury.cam.NetworkParticipantResourceStubs.GLOBAL_PARTICIPANT_ID;
import static com.inttra.mercury.cam.TestUtil.executeRequest;
import static com.inttra.mercury.cam.TestUtil.fromJson;
import static com.inttra.mercury.cam.TestUtil.readFile;
import static com.inttra.mercury.cam.TestUtil.toJson;
import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.assertThat;

public class SupplyImportTest extends TestDataContext {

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

    public static final String TEST_COMMENTS = "Süd is good comment.";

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
}
