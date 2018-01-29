package com.inttra.mercury.cam.customer;

import com.google.common.base.Charsets;
import com.google.common.io.Resources;
import com.google.inject.Module;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.service.es.ElasticSearchNodeRule;
import com.inttra.mercury.cam.guice.ElasticSearchModule;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.indices.CreateIndex;
import io.searchbox.indices.mapping.PutMapping;
import org.elasticsearch.common.settings.Settings;
import org.elasticsearch.common.xcontent.XContentType;
import org.glassfish.jersey.test.grizzly.GrizzlyWebTestContainerFactory;
import org.junit.ClassRule;
import org.junit.Rule;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import static java.util.Collections.singletonList;
import static org.mockito.BDDMockito.given;

public class CustomerTestFixture extends TestDataContext {
    @ClassRule
    public static ElasticSearchNodeRule NODE_RULE = new ElasticSearchNodeRule()
            .addAction(CustomerTestFixture::createIndex)
            .addAction(CustomerTestFixture::putMapping);

    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .setTestContainerFactory(new GrizzlyWebTestContainerFactory())
            .addProvider(new AuthValueFactoryProvider.Binder<>(User.class))
            .addProvider(new OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator(credentials -> Optional.of(user))
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addResource(injector.getInstance(CustomerResource.class))
            .build();

    @Override
    protected List<Module> getAdditionalModules() {
        return singletonList(new ElasticSearchModule(NODE_RULE.client()));
    }

    private static void putMapping(JestClient jestClient) {
        try {
            String mapping = Resources.toString(Resources.getResource("es/customer-type-mapping.json"), Charsets.UTF_8);

            JestResult jestResult = jestClient.execute(new PutMapping.Builder("customers", "customer",
                    mapping).build());
            if (!jestResult.isSucceeded()) {
                throw new RuntimeException(jestResult.getErrorMessage());
            }
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    private static void createIndex(JestClient jestClient) {
        try {
            String settings = Resources.toString(Resources.getResource("es/customer-settings.json"), Charsets.UTF_8);
            JestResult jestResult = jestClient.execute(new CreateIndex.Builder("customers")
                    .settings(Settings.builder().loadFromSource(settings, XContentType.JSON).build().getAsMap())
                    .build());
            if (!jestResult.isSucceeded()) {
                throw new RuntimeException(jestResult.getErrorMessage());
            }
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    protected void setUpNetworkParticipantService() {
        NetworkParticipant controllingBranchParticipant = new NetworkParticipant();
        controllingBranchParticipant.setGlobalParentId(GLOBAL_PARTICIPANT_ID);
        controllingBranchParticipant.setId(100);
        controllingBranchParticipant.setName("TEST me");
        given(networkParticipantClientMock.getNetworkParticipantByInttraCompanyId(COMPANY_ID))
                .willReturn(Optional.of(controllingBranchParticipant));
        given(networkParticipantClientMock.getGlobalParticipantId(COMPANY_ID))
                .willReturn(GLOBAL_PARTICIPANT_ID);
    }
}
