package com.inttra.mercury.cam.contract;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.HttpResponse;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.resources.ContractResource;
import com.inttra.mercury.cam.core.SocketUtils;
import com.inttra.mercury.cam.customer.model.Address;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerService;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.junit.Rule;
import org.junit.Test;

import javax.ws.rs.client.Entity;
import java.util.Optional;

import static com.inttra.mercury.cam.NetworkParticipantResourceStubs.GLOBAL_PARTICIPANT_ID;
import static com.inttra.mercury.cam.TestUtil.executeRequest;
import static com.inttra.mercury.cam.TestUtil.fromJson;
import static com.inttra.mercury.cam.TestUtil.readFile;
import static com.inttra.mercury.cam.TestUtil.toJson;
import static org.assertj.core.api.Assertions.assertThat;

public class ContractFunctionalTest extends TestDataContext {

    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .setTestContainerFactory(SocketUtils.createTestContainerFactory())
            .addProvider(new AuthValueFactoryProvider.Binder<>(User.class))
            .addProvider(new OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator(credentials -> Optional.of(user))
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addResource(injector.getInstance(ContractResource.class))
            .build();

    private CustomerService customerService = injector.getInstance(CustomerService.class);

    @Test
    public void shouldCreateTermMqcContract() throws Exception {
        // given
        customerService.addCustomer(Customer.builder()
                .customerKey("accountHashKey")
                .name("My Customer")
                .alias("The Customer")
                .address(Address.builder().build())
                .globalManagingParticipantId(GLOBAL_PARTICIPANT_ID)
                .build());
        String request = readFile("post_term_mqc_contract_request.json", getClass());
        String expectedResponse = readFile("post_term_mqc_contract_response.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/contracts").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(200);

        Contract actual = fromJson(response.getBody(), Contract.class);

        assertThat(toJson(actual)).isEqualTo(expectedResponse);
    }

    @Test
    public void shouldCreateContractMqcContract() throws Exception {
        // given
        customerService.addCustomer(Customer.builder()
                .customerKey("accountHashKey")
                .name("My Customer")
                .alias("The Customer")
                .address(Address.builder().build())
                .globalManagingParticipantId(GLOBAL_PARTICIPANT_ID)
                .build());
        String request = readFile("post_contract_mqc_contract_request.json", getClass());
        String expectedResponse = readFile("post_contract_mqc_contract_response.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/contracts").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(200);

        Contract actual = fromJson(response.getBody(), Contract.class);

        assertThat(toJson(actual)).isEqualTo(expectedResponse);
    }

    @Test
    public void shouldCreateContractWithCorrectTradelane() throws Exception {
        // given
        customerService.addCustomer(Customer.builder()
                .customerKey("accountHashKey")
                .name("My Customer")
                .alias("The Customer")
                .address(Address.builder().build())
                .globalManagingParticipantId(GLOBAL_PARTICIPANT_ID)
                .build());
        String request = readFile("contract_with_tradelane_request.json", getClass());
        String expectedResponse = readFile("contract_with_tradelane_response.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/contracts").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(200);

        Contract actual = fromJson(response.getBody(), Contract.class);

        assertThat(toJson(actual)).isEqualTo(expectedResponse);
    }

    @Test
    public void shouldFailContractCreationWithBadTradelane() throws Exception {
        // given
        customerService.addCustomer(Customer.builder()
                .customerKey("accountHashKey")
                .name("My Customer")
                .alias("The Customer")
                .address(Address.builder().build())
                .globalManagingParticipantId(GLOBAL_PARTICIPANT_ID)
                .build());
        String request = readFile("contract_with_bad_tradelane_request.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/contracts").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(422);
    }
}
