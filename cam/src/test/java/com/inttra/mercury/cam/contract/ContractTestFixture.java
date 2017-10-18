package com.inttra.mercury.cam.contract;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.contract.upload.ContractCsvReader;
import com.inttra.mercury.cam.contract.upload.ContractImportResource;
import com.inttra.mercury.cam.contract.resources.ContractResource;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.contract.upload.ContractImportService;
import com.inttra.mercury.cam.contract.upload.ContractImportValidationService;
import com.inttra.mercury.cam.core.service.AuditService;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.glassfish.jersey.media.multipart.MultiPartFeature;
import org.glassfish.jersey.test.grizzly.GrizzlyWebTestContainerFactory;
import org.junit.Rule;

import java.util.Optional;

public class ContractTestFixture extends TestDataContext {
    private AuditService auditService = new AuditService(CLOCK);
    private ContractService contractService = new ContractService(contractDao, auditService, networkParticipantClientMock);
    private ContractImportService contractImportService = new ContractImportService(new ContractCsvReader(), networkParticipantClientMock, auditService, new ContractImportValidationService(networkParticipantClientMock, contractDao), contractDao);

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
