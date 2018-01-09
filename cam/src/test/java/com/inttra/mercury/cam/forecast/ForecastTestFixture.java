package com.inttra.mercury.cam.forecast;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.contract.service.ContractTrackerService;
import com.inttra.mercury.cam.core.InttraSecurityContext;
import com.inttra.mercury.cam.core.enricher.AllocationPreferenceContractDatesEnricher;
import com.inttra.mercury.cam.core.enricher.SeaportContinentEnricher;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.ContainerTypeService;
import com.inttra.mercury.cam.core.service.es.ElasticSearchRepository;
import com.inttra.mercury.cam.core.service.external.CachingCountryToContinentService;
import com.inttra.mercury.cam.customer.service.CustomerService;
import com.inttra.mercury.cam.excel.forecast.mapper.AllocationPreferenceListMapper;
import com.inttra.mercury.cam.excel.forecast.mapper.AllocationPreferenceMapper;
import com.inttra.mercury.cam.excel.forecast.mapper.CarrierMapper;
import com.inttra.mercury.cam.excel.forecast.mapper.ForecastDetailsMapper;
import com.inttra.mercury.cam.excel.forecast.mapper.MultiForecastMapper;
import com.inttra.mercury.cam.excel.forecast.mapper.QuantitiesMapper;
import com.inttra.mercury.cam.forecast.resources.ForecastResource;
import com.inttra.mercury.cam.forecast.service.ForecastEnricher;
import com.inttra.mercury.cam.forecast.service.ForecastExternalDataReceiver;
import com.inttra.mercury.cam.forecast.service.ForecastExternalDataValidator;
import com.inttra.mercury.cam.forecast.service.ForecastImportService;
import com.inttra.mercury.cam.forecast.service.ForecastOutboundEnricher;
import com.inttra.mercury.cam.forecast.service.ForecastPersistenceHelper;
import com.inttra.mercury.cam.forecast.service.ForecastService;
import com.inttra.mercury.cam.forecast.validator.AllocationPreferenceValidator;
import com.inttra.mercury.cam.forecast.validator.ContractValidator;
import com.inttra.mercury.cam.forecast.validator.ForecastValidator;
import com.inttra.mercury.cam.forecast.validator.PartnershipValidator;
import com.inttra.mercury.cam.forecast.validator.PortValidator;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.glassfish.jersey.test.grizzly.GrizzlyWebTestContainerFactory;
import org.junit.Rule;

import java.util.Optional;

import static org.mockito.Mockito.mock;

public abstract class ForecastTestFixture extends TestDataContext {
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

    private ForecastValidator weeklyQuantityValidator = new ForecastValidator(clock);
    private PartnershipValidator partnershipValidator = new PartnershipValidator(networkParticipantClientMock);
    private ContractValidator contractValidator = new ContractValidator(contractService);
    private QuantitiesMapper quantitiesMapper = new QuantitiesMapper(weeklyQuantityValidator);
    private CarrierMapper carrierMapper = new CarrierMapper(networkParticipantClientMock, partnershipValidator);
    private AllocationPreferenceMapper allocationPreferenceMapper = new AllocationPreferenceMapper(networkParticipantClientMock, carrierServiceClientMock, carrierMapper, contractValidator);
    private AllocationPreferenceValidator allocationPreferenceValidator = new AllocationPreferenceValidator();
    private AllocationPreferenceListMapper allocationPreferenceListMapper = new AllocationPreferenceListMapper(allocationPreferenceValidator, allocationPreferenceMapper);
    private PortValidator portValidator = new PortValidator();
    private ForecastDetailsMapper forecastDetailsMapper = new ForecastDetailsMapper(allocationPreferenceListMapper, geographyClientMock, customerService, portValidator);
    private MultiForecastMapper multiForecastMapper = new MultiForecastMapper(forecastDetailsMapper, quantitiesMapper);
    private ForecastPersistenceHelper forecastPersistenceHelper = new ForecastPersistenceHelper(auditService, forecastEnricher, externalDataReceiver, forecastDao, contractTrackerService);
    private final SeaportContinentEnricher seaportContinentEnricher = new SeaportContinentEnricher(new CachingCountryToContinentService(carrierServiceClientMock));
    private ForecastOutboundEnricher outboundForecastEnricher = new ForecastOutboundEnricher(seaportContinentEnricher, new AllocationPreferenceContractDatesEnricher());
    private ForecastValidator forecastValidator = new ForecastValidator(clock);
    private ForecastService forecastService = new ForecastService(forecastDao, auditService, networkParticipantClientMock, externalDataReceiver, forecastExternalDataValidator, forecastEnricher, outboundForecastEnricher, contractTrackerService, forecastValidator);
    private ForecastImportService forecastImportService = new ForecastImportService(forecastPersistenceHelper, multiForecastMapper, networkParticipantClientMock);

    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .setTestContainerFactory(new GrizzlyWebTestContainerFactory())
            .addProvider(new AuthValueFactoryProvider.Binder<>(User.class))
            .addProvider(new OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator(credentials -> Optional.of(user))
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addResource(new ForecastResource(forecastService, forecastImportService))
            .build();

}
