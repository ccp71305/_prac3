package com.inttra.mercury.cam.customer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Charsets;
import com.google.common.io.Resources;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.core.InttraSecurityContext;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.es.ElasticSearchNodeRule;
import com.inttra.mercury.cam.core.service.es.ElasticSearchRepository;
import com.inttra.mercury.cam.customer.service.CustomerSearchService;
import com.inttra.mercury.cam.customer.service.CustomerWriteService;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.jackson.Jackson;
import io.dropwizard.testing.junit.ResourceTestRule;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.indices.CreateIndex;
import io.searchbox.indices.mapping.PutMapping;
import org.glassfish.jersey.test.grizzly.GrizzlyWebTestContainerFactory;
import org.junit.ClassRule;
import org.junit.Rule;

import java.io.IOException;
import java.util.Optional;

public class CustomerTestFixture extends TestDataContext {
    private InttraSecurityContext userContext = new InttraSecurityContext(() -> user);
    private AuditService auditService = new AuditService(clock, userContext);
    protected final ObjectMapper objectMapper = Jackson.newObjectMapper();
    private final ElasticSearchRepository repository = new ElasticSearchRepository(NODE_RULE.client(), objectMapper);
    final CustomerWriteService customerWriteService = new CustomerWriteService(customerDao, networkParticipantClientMock, auditService, userContext, repository);
    final CustomerSearchService customerSearchService = new CustomerSearchService(networkParticipantClientMock, repository, userContext);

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
            .addResource(new CustomerResource(customerWriteService, customerSearchService))
            .build();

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
            JestResult jestResult = jestClient.execute(new CreateIndex.Builder("customers").build());
            if (!jestResult.isSucceeded()) {
                throw new RuntimeException(jestResult.getErrorMessage());
            }
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}
