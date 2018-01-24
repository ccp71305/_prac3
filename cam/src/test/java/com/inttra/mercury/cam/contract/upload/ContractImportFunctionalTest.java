package com.inttra.mercury.cam.contract.upload;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.HttpResponse;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.contract.resources.ContractImportResource;
import com.inttra.mercury.cam.excel.ImportResult;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.glassfish.jersey.test.grizzly.GrizzlyWebTestContainerFactory;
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
    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .setTestContainerFactory(new GrizzlyWebTestContainerFactory())
            .addProvider(new AuthValueFactoryProvider.Binder<>(User.class))
            .addProvider(new OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator(credentials -> Optional.of(user))
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addResource(injector.getInstance(ContractImportResource.class))
            .build();

    @Test
    public void shouldSuccessfullyImportContracts() throws Exception {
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
}
