package com.inttra.mercury.cam.customer;

import com.google.common.base.Charsets;
import com.google.common.io.Resources;
import com.google.inject.Module;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.core.SocketUtils;
import com.inttra.mercury.cam.core.service.es.ElasticSearchNodeRule;
import com.inttra.mercury.cam.guice.ElasticSearchModule;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.indices.CreateIndex;
import io.searchbox.indices.DeleteIndex;
import io.searchbox.indices.mapping.PutMapping;
import org.elasticsearch.common.settings.Settings;
import org.elasticsearch.common.xcontent.XContentType;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import static java.util.Collections.singletonList;

public class CustomerTestFixture extends TestDataContext {
    private static final String CUSTOMERS_INDEX = "customers";

    @ClassRule
    public static ElasticSearchNodeRule NODE_RULE = new ElasticSearchNodeRule();

    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .setTestContainerFactory(SocketUtils.createTestContainerFactory())
            .addProvider(new AuthValueFactoryProvider.Binder<>(User.class))
            .addProvider(new OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator(credentials -> Optional.of(user))
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addResource(injector.getInstance(CustomerResource.class))
            .build();

    @Before
    public void beforeEachTest() {
        deleteIndex(NODE_RULE.client());
        createIndex(NODE_RULE.client());
        putMapping(NODE_RULE.client());
    }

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

    private static void deleteIndex(JestClient jestClient) {
        try {
            jestClient.execute(new DeleteIndex.Builder("customers").build());
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    private static void createIndex(JestClient jestClient) {
        try {
            String settings = Resources.toString(Resources.getResource("es/customer-settings.json"), Charsets.UTF_8);
            JestResult jestResult = jestClient.execute(new CreateIndex.Builder(CUSTOMERS_INDEX)
                    .settings(Settings.builder().loadFromSource(settings, XContentType.JSON).build().getAsMap())
                    .build());
            if (!jestResult.isSucceeded()) {
                throw new RuntimeException(jestResult.getErrorMessage());
            }
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}
