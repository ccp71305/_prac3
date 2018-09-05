package com.inttra.mercury.cam.contract.upload;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.HttpResponse;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.contract.resources.ContractImportResource;
import com.inttra.mercury.cam.core.SocketUtils;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.excel.ImportResult;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import javax.ws.rs.client.Entity;
import java.util.Optional;

import static com.inttra.mercury.cam.TestUtil.executeRequest;
import static com.inttra.mercury.cam.TestUtil.fromJson;
import static com.inttra.mercury.cam.TestUtil.readFile;
import static com.inttra.mercury.cam.TestUtil.toJson;
import static org.assertj.core.api.Assertions.assertThat;

public class ContractImportFunctionalTest extends TestDataContext {
    @Before
    public void setUp() throws Exception {
        super.setUp();

        Customer customer = Customer.builder()
                .alias("ACCOUNTALIAS1")
                .globalManagingParticipantId(190)
                .managingParticipantId(190)
                .build();
        customerDao.save(customer);

        customer = Customer.builder()
                .alias("ACCOUNTALIAS2")
                .globalManagingParticipantId(190)
                .managingParticipantId(190)
                .build();
        customerDao.save(customer);

        customer = Customer.builder()
                .alias("ACCOUNTALIAS3")
                .globalManagingParticipantId(190)
                .managingParticipantId(190)
                .build();
        customerDao.save(customer);
    }

    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .setTestContainerFactory(SocketUtils.createTestContainerFactory())
            .addProvider(new AuthValueFactoryProvider.Binder<>(User.class))
            .addProvider(new OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator(credentials -> Optional.of(user))
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addResource(injector.getInstance(ContractImportResource.class))
            .build();

    @Test
    public void shouldImportValidContracts() throws Exception {
        //given

        String request = readFile("success_contracts_template_request.json", getClass());
        String expectedResponse = readFile("success_contracts_template_response.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/contracts/import").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(200);
        ImportResult actual = fromJson(response.getBody(), ImportResult.class);
        assertThat(toJson(actual)).isEqualTo(expectedResponse);
    }

    @Test
    public void shouldNotImportInvalidContracts() throws Exception {
        //given
        String request = readFile("fail_contracts_template_request.json", getClass());
        String expectedResponse = readFile("fail_contracts_template_response.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/contracts/import").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(422);
        ImportResult actual = fromJson(response.getBody(), ImportResult.class);
        assertThat(toJson(actual)).isEqualTo(expectedResponse);
    }

    @Test
    public void shouldNotImportAlreadyExistingContracts() throws Exception {
        //given
        String request = readFile("success_contracts_template_request.json", getClass());
        String expectedResponse = readFile("fail_already_exists_contracts_template_response.json", getClass());

        //when
        executeRequest(() -> resources.target("/contracts/import").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(request)));
        HttpResponse response = executeRequest(() -> resources.target("/contracts/import").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(422);
        ImportResult actual = fromJson(response.getBody(), ImportResult.class);
        assertThat(toJson(actual)).isEqualTo(expectedResponse);
    }

    @Test
    public void shouldNotImportIncorrectSheet() throws Exception {
        //given
        String request = readFile("fail_incorrect_sheet_contracts_template_request.json", getClass());
        String expectedResponse = readFile("fail_incorrect_sheet_contracts_template_response.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/contracts/import").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(422);
        ImportResult actual = fromJson(response.getBody(), ImportResult.class);
        assertThat(toJson(actual)).isEqualTo(expectedResponse);
    }
}
