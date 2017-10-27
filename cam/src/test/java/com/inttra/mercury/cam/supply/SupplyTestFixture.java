package com.inttra.mercury.cam.supply;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.forecast.service.ForecastService;
import com.inttra.mercury.cam.supply.resources.SupplyResource;
import com.inttra.mercury.cam.supply.service.SupplyExternalDataCollector;
import com.inttra.mercury.cam.supply.service.SupplyExternalDataValidator;
import com.inttra.mercury.cam.supply.service.SupplyFactory;
import com.inttra.mercury.cam.supply.service.SupplyService;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.glassfish.jersey.test.grizzly.GrizzlyWebTestContainerFactory;
import org.junit.Rule;

import java.util.Optional;

public abstract class SupplyTestFixture extends TestDataContext {

    private AuditService auditService = new AuditService(CLOCK);
    private ContractService contractService = new ContractService(contractDao, auditService, networkParticipantClientMock);
    private SupplyExternalDataCollector supplyExternalDataCollector = new SupplyExternalDataCollector(networkParticipantClientMock, carrierServiceClientMock, contractService, geographyClientMock);
    private SupplyExternalDataValidator supplyExternalDataValidator = new SupplyExternalDataValidator(networkParticipantClientMock);
    private SupplyFactory supplyFactory = new SupplyFactory(auditService);
    protected ForecastService forecastService = new ForecastService(forecastDao, auditService,
            networkParticipantClientMock, null, null, null);
    protected SupplyService supplyService = new SupplyService(supplyDao,
            networkParticipantClientMock, supplyExternalDataCollector, supplyExternalDataValidator,
            supplyFactory, auditService, forecastService);

    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .setTestContainerFactory(new GrizzlyWebTestContainerFactory())
            .addProvider(new AuthValueFactoryProvider.Binder<>(User.class))
            .addProvider(new OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator(credentials -> Optional.of(user))
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addResource(new SupplyResource(supplyService, forecastService))
            .build();

}
