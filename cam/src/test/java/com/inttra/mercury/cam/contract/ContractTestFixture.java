package com.inttra.mercury.cam.contract;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.contract.csv.CommitmentsGrouper;
import com.inttra.mercury.cam.contract.csv.ContractCsvReader;
import com.inttra.mercury.cam.contract.csv.ContractsCsvReadService;
import com.inttra.mercury.cam.contract.resources.ContractImportResource;
import com.inttra.mercury.cam.contract.resources.ContractResource;
import com.inttra.mercury.cam.contract.service.ContractImportService;
import com.inttra.mercury.cam.contract.service.ContractImportValidationService;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.contract.service.ContractTrackerService;
import com.inttra.mercury.cam.core.InttraSecurityContext;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.es.ElasticSearchRepository;
import com.inttra.mercury.cam.customer.service.CustomerService;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.glassfish.jersey.media.multipart.MultiPartFeature;
import org.glassfish.jersey.test.grizzly.GrizzlyWebTestContainerFactory;
import org.junit.Rule;

import java.util.Optional;

import static org.mockito.Mockito.mock;

public class ContractTestFixture extends TestDataContext {
    private final InttraSecurityContext userContext = new InttraSecurityContext(() -> user);
    private final AuditService auditService = new AuditService(clock, userContext);
    private final ContractTrackerService contractTrackerService = new ContractTrackerService(contractTrackerDao);
    private final ElasticSearchRepository elasticSearchRepository = mock(ElasticSearchRepository.class);
    protected final CustomerService customerService = new CustomerService(customerDao, networkParticipantClientMock, auditService, userContext, elasticSearchRepository);
    private final ContractService contractService = new ContractService(contractDao, auditService, networkParticipantClientMock, contractTrackerService, customerService);
    private final ContractsCsvReadService csvReadService = new ContractsCsvReadService(customerService, networkParticipantClientMock, new ContractCsvReader(), new CommitmentsGrouper());
    private final ContractImportService contractImportService = new ContractImportService(csvReadService, networkParticipantClientMock, new ContractImportValidationService(contractService), contractService);

    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .setClientConfigurator(client -> client.register(MultiPartFeature.class))
            .setTestContainerFactory(new GrizzlyWebTestContainerFactory())
            .addProvider(new AuthValueFactoryProvider.Binder<>(User.class))
            .addProvider(new OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator(credentials -> Optional.of(user))
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addProvider(MultiPartFeature.class)
            .addResource(new ContractResource(contractService))
            .addResource(new ContractImportResource(contractImportService))
            .build();
}
