package com.inttra.mercury.cam.supply;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.contract.service.ContractTrackerService;
import com.inttra.mercury.cam.core.InttraSecurityContext;
import com.inttra.mercury.cam.core.enricher.SupplyContractDatesEnricher;
import com.inttra.mercury.cam.core.enricher.SupplyPortOfLoadEnricher;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.es.ElasticSearchRepository;
import com.inttra.mercury.cam.core.service.external.CachingCarrierServicePortsService;
import com.inttra.mercury.cam.customer.service.CustomerService;
import com.inttra.mercury.cam.excel.supply.ExcelRowToSupplyMapper;
import com.inttra.mercury.cam.supply.resources.SupplyResource;
import com.inttra.mercury.cam.supply.service.SupplyExternalDataCollector;
import com.inttra.mercury.cam.supply.service.SupplyExternalDataValidator;
import com.inttra.mercury.cam.supply.service.SupplyFactory;
import com.inttra.mercury.cam.supply.service.SupplyImportService;
import com.inttra.mercury.cam.supply.service.SupplyOutboundEnricher;
import com.inttra.mercury.cam.supply.service.SupplyService;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.glassfish.jersey.test.grizzly.GrizzlyWebTestContainerFactory;
import org.junit.Rule;

import java.util.Optional;

import static org.mockito.Mockito.mock;

public abstract class SupplyTestFixture extends TestDataContext {

    private InttraSecurityContext userContext = new InttraSecurityContext(() -> user);
    private AuditService auditService = new AuditService(clock, userContext);
    private ContractTrackerService contractTrackerService = new ContractTrackerService(contractTrackerDao);
    private final ElasticSearchRepository elasticSearchRepository = mock(ElasticSearchRepository.class);
    private final CustomerService customerService = new CustomerService(customerDao, networkParticipantClientMock, auditService, userContext, elasticSearchRepository);
    private ContractService contractService = new ContractService(contractDao, auditService, networkParticipantClientMock, contractTrackerService, customerService);
    private SupplyExternalDataCollector supplyExternalDataCollector = new SupplyExternalDataCollector(networkParticipantClientMock, carrierServiceClientMock, contractService, geographyClientMock, userContext);
    private SupplyExternalDataValidator supplyExternalDataValidator = new SupplyExternalDataValidator(networkParticipantClientMock);
    private SupplyFactory supplyFactory = new SupplyFactory(auditService);
    private CachingCarrierServicePortsService cachingCarrierServicePortsService = new CachingCarrierServicePortsService(carrierServiceClientMock);
    private final SupplyOutboundEnricher supplyEnricher = new SupplyOutboundEnricher(new SupplyPortOfLoadEnricher(cachingCarrierServicePortsService), new SupplyContractDatesEnricher());
    protected SupplyService supplyService = new SupplyService(supplyDao,
            networkParticipantClientMock, supplyExternalDataCollector, supplyExternalDataValidator,
            supplyFactory, supplyEnricher, contractTrackerService, auditService);

    private final ExcelRowToSupplyMapper rowToSupplyMapper = new ExcelRowToSupplyMapper(networkParticipantClientMock, carrierServiceClientMock, geographyClientMock);
    private final SupplyImportService supplyImportService = new SupplyImportService(rowToSupplyMapper, supplyService);

    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .setTestContainerFactory(new GrizzlyWebTestContainerFactory())
            .addProvider(new AuthValueFactoryProvider.Binder<>(User.class))
            .addProvider(new OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator(credentials -> Optional.of(user))
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addResource(new SupplyResource(supplyService, supplyImportService))
            .build();
}
