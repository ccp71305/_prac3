package com.inttra.mercury.cam.forecast;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.contract.service.ContractTrackerService;
import com.inttra.mercury.cam.core.enricher.AllocationPreferenceContractDatesEnricher;
import com.inttra.mercury.cam.core.enricher.SeaportContinentEnricher;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.ContainerTypeService;
import com.inttra.mercury.cam.core.service.external.CachingCountryToContinentService;
import com.inttra.mercury.cam.excel.forecast.ExcelRowToForecastMapper;
import com.inttra.mercury.cam.excel.forecast.ForecastRecordParser;
import com.inttra.mercury.cam.forecast.resources.ForecastResource;
import com.inttra.mercury.cam.forecast.service.ForecastEnricher;
import com.inttra.mercury.cam.forecast.service.ForecastExternalDataReceiver;
import com.inttra.mercury.cam.forecast.service.ForecastExternalDataValidator;
import com.inttra.mercury.cam.forecast.service.ForecastImportService;
import com.inttra.mercury.cam.forecast.service.ForecastOutboundEnricher;
import com.inttra.mercury.cam.forecast.service.ForecastPersistenceHelper;
import com.inttra.mercury.cam.forecast.service.ForecastService;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.glassfish.jersey.test.grizzly.GrizzlyWebTestContainerFactory;
import org.junit.Rule;

import java.util.Optional;

public abstract class ForecastTestFixture extends TestDataContext {

    private AuditService auditService = new AuditService(CLOCK);
    private ContainerTypeService containerTypeService = new ContainerTypeService(networkParticipantClientMock);
    private ContractTrackerService contractTrackerService = new ContractTrackerService(contractTrackerDao);
    private ContractService contractService = new ContractService(contractDao, auditService, networkParticipantClientMock, contractTrackerService);
    private ForecastExternalDataReceiver externalDataReceiver = new ForecastExternalDataReceiver(geographyClientMock, networkParticipantClientMock, contractService, containerTypeService);
    private ForecastExternalDataValidator forecastExternalDataValidator = new ForecastExternalDataValidator(carrierServiceClientMock);
    private ForecastEnricher forecastEnricher = new ForecastEnricher();
    private ExcelRowToForecastMapper forecastMapper = new ExcelRowToForecastMapper(geographyClientMock, networkParticipantClientMock, carrierServiceClientMock);
    private ForecastPersistenceHelper forecastPersistenceHelper = new ForecastPersistenceHelper(auditService, forecastEnricher, externalDataReceiver, forecastDao, contractTrackerService);
    private final SeaportContinentEnricher seaportContinentEnricher = new SeaportContinentEnricher(new CachingCountryToContinentService(carrierServiceClientMock));
    private ForecastOutboundEnricher outboundForecastEnricher = new ForecastOutboundEnricher(seaportContinentEnricher, new AllocationPreferenceContractDatesEnricher());
    private ForecastService forecastService = new ForecastService(forecastDao, auditService, networkParticipantClientMock, externalDataReceiver, forecastExternalDataValidator, forecastEnricher, outboundForecastEnricher, contractTrackerService);
    private ForecastImportService forecastImportService = new ForecastImportService(forecastPersistenceHelper, forecastMapper, forecastExternalDataValidator, externalDataReceiver, new ForecastRecordParser(), networkParticipantClientMock);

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
