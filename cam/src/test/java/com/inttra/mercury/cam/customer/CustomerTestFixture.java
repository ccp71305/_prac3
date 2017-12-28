package com.inttra.mercury.cam.customer;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.core.InttraSecurityContext;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.customer.service.CustomerSearchService;
import com.inttra.mercury.cam.customer.service.CustomerWriteService;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.glassfish.jersey.test.grizzly.GrizzlyWebTestContainerFactory;
import org.junit.Rule;

import java.util.Optional;

public class CustomerTestFixture extends TestDataContext {
    private InttraSecurityContext userContext = new InttraSecurityContext(() -> user);
    private AuditService auditService = new AuditService(clock, userContext);
    private CustomerWriteService customerWriteService = new CustomerWriteService(customerDao, networkParticipantClientMock, auditService, userContext);
    private final CustomerSearchService customerSearchService = new CustomerSearchService(customerDao, networkParticipantClientMock, userContext);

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
}
