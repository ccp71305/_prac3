package com.inttra.mercury.cam.allocation;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.allocation.model.RichAllocationToAllocationDetailsMapper;
import com.inttra.mercury.cam.allocation.resources.AllocationResource;
import com.inttra.mercury.cam.allocation.service.AllocationService;
import com.inttra.mercury.cam.allocation.service.ForecastToRichAllocationsMapper;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.contract.service.ContractTrackerService;
import com.inttra.mercury.cam.core.InttraSecurityContext;
import com.inttra.mercury.cam.core.enricher.AllocationPreferenceContractDatesEnricher;
import com.inttra.mercury.cam.core.enricher.SeaportContinentEnricher;
import com.inttra.mercury.cam.core.enricher.SupplyContractDatesEnricher;
import com.inttra.mercury.cam.core.enricher.SupplyPortOfLoadEnricher;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.ContainerTypeService;
import com.inttra.mercury.cam.core.service.es.ElasticSearchRepository;
import com.inttra.mercury.cam.core.service.external.CachingCarrierServicePortsService;
import com.inttra.mercury.cam.core.service.external.CachingContainerTypeService;
import com.inttra.mercury.cam.core.service.external.CachingCountryToContinentService;
import com.inttra.mercury.cam.customer.service.CustomerService;
import com.inttra.mercury.cam.forecast.service.ForecastEnricher;
import com.inttra.mercury.cam.forecast.service.ForecastExternalDataReceiver;
import com.inttra.mercury.cam.forecast.service.ForecastExternalDataValidator;
import com.inttra.mercury.cam.forecast.service.ForecastOutboundEnricher;
import com.inttra.mercury.cam.forecast.service.ForecastService;
import com.inttra.mercury.cam.forecast.validator.ForecastValidator;
import com.inttra.mercury.cam.forecast.validator.PortValidator;
import com.inttra.mercury.cam.supply.service.SupplyExternalDataCollector;
import com.inttra.mercury.cam.supply.service.SupplyExternalDataValidator;
import com.inttra.mercury.cam.supply.service.SupplyFactory;
import com.inttra.mercury.cam.supply.service.SupplyOutboundEnricher;
import com.inttra.mercury.cam.supply.service.SupplyService;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.glassfish.jersey.test.grizzly.GrizzlyWebTestContainerFactory;
import org.junit.Rule;

import java.util.Optional;

import static org.mockito.Mockito.mock;

public class AllocationServiceTestFixture extends TestDataContext {
    private final InttraSecurityContext userContext = new InttraSecurityContext(() -> user);
    private AuditService auditService = new AuditService(clock, userContext);
    private ContainerTypeService containerTypeService = new ContainerTypeService(networkParticipantClientMock);
    private ContractTrackerService contractTrackerService = new ContractTrackerService(contractTrackerDao);
    private final ElasticSearchRepository elasticSearchRepository = mock(ElasticSearchRepository.class);
    protected final CustomerService customerService = new CustomerService(customerDao, networkParticipantClientMock, auditService, userContext, elasticSearchRepository);
    private ContractService contractService = new ContractService(contractDao, auditService, networkParticipantClientMock, contractTrackerService, customerService);
    private ForecastExternalDataReceiver externalDataReceiver = new ForecastExternalDataReceiver(geographyClientMock, networkParticipantClientMock, contractService, containerTypeService, customerService);
    private ForecastExternalDataValidator forecastExternalDataValidator = new ForecastExternalDataValidator(carrierServiceClientMock, new PortValidator());
    private ForecastEnricher forecastEnricher = new ForecastEnricher();
    private final SeaportContinentEnricher seaportContinentEnricher = new SeaportContinentEnricher(new CachingCountryToContinentService(carrierServiceClientMock));
    private ForecastOutboundEnricher outboundForecastEnricher = new ForecastOutboundEnricher(seaportContinentEnricher, new AllocationPreferenceContractDatesEnricher());
    private ForecastValidator forecastValidator = new ForecastValidator(clock);
    protected final ForecastService forecastService = new ForecastService(forecastDao, auditService, networkParticipantClientMock, externalDataReceiver, forecastExternalDataValidator, forecastEnricher, outboundForecastEnricher, contractTrackerService, forecastValidator);


    private SupplyExternalDataCollector supplyExternalDataCollector = new SupplyExternalDataCollector(networkParticipantClientMock, carrierServiceClientMock, contractService, geographyClientMock, userContext);
    private SupplyExternalDataValidator supplyExternalDataValidator = new SupplyExternalDataValidator(networkParticipantClientMock);
    private SupplyFactory supplyFactory = new SupplyFactory(auditService);
    private CachingCarrierServicePortsService cachingCarrierServicePortsService = new CachingCarrierServicePortsService(carrierServiceClientMock);
    private final SupplyOutboundEnricher supplyEnricher = new SupplyOutboundEnricher(new SupplyPortOfLoadEnricher(cachingCarrierServicePortsService), new SupplyContractDatesEnricher());
    protected final SupplyService supplyService = new SupplyService(supplyDao,
            networkParticipantClientMock, supplyExternalDataCollector, supplyExternalDataValidator,
            supplyFactory, supplyEnricher, contractTrackerService, auditService);


    private final ForecastToRichAllocationsMapper forecastToRichAllocationsMapper = new ForecastToRichAllocationsMapper(supplyDao);
    private final AllocationService allocationService = new AllocationService(supplyService, forecastService,
            forecastToRichAllocationsMapper, new RichAllocationToAllocationDetailsMapper(new CachingContainerTypeService(containerTypeService)), auditService);

    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .setTestContainerFactory(new GrizzlyWebTestContainerFactory())
            .addProvider(new AuthValueFactoryProvider.Binder<>(User.class))
            .addProvider(new OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator(credentials -> Optional.of(user))
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addResource(new AllocationResource(allocationService))
            .build();
}
