package com.inttra.mercury.cam.bookingnotice;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.allocation.service.AllocationService;
import com.inttra.mercury.cam.allocation.service.ForecastToRichAllocationsMapper;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeDao;
import com.inttra.mercury.cam.bookingnotice.resources.BookingNoticeResource;
import com.inttra.mercury.cam.bookingnotice.resources.ResponseHandler;
import com.inttra.mercury.cam.bookingnotice.service.AllocationCriteriaBuilder;
import com.inttra.mercury.cam.bookingnotice.service.AllocationMatchingService;
import com.inttra.mercury.cam.bookingnotice.service.BookingAllocationService;
import com.inttra.mercury.cam.bookingnotice.service.BookingNoticeMatcher;
import com.inttra.mercury.cam.bookingnotice.service.BookingNoticeMatcherHelper;
import com.inttra.mercury.cam.bookingnotice.service.BookingNoticeSubmitterService;
import com.inttra.mercury.cam.bookingnotice.service.BookingNoticeValidator;
import com.inttra.mercury.cam.bookingnotice.service.ExternalConfirmAmendBookingAllocationRule;
import com.inttra.mercury.cam.bookingnotice.service.ExternalConfirmRequestBookingAllocationRule;
import com.inttra.mercury.cam.bookingnotice.service.INTTRAConfirmBookingAllocationRule;
import com.inttra.mercury.cam.bookingnotice.service.TerminatingStateBookingAllocationRule;
import com.inttra.mercury.cam.contract.persistence.ContractDao;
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
import com.inttra.mercury.cam.forecast.persistence.ForecastDao;
import com.inttra.mercury.cam.forecast.service.ForecastEnricher;
import com.inttra.mercury.cam.forecast.service.ForecastExternalDataReceiver;
import com.inttra.mercury.cam.forecast.service.ForecastExternalDataValidator;
import com.inttra.mercury.cam.forecast.service.ForecastOutboundEnricher;
import com.inttra.mercury.cam.forecast.service.ForecastService;
import com.inttra.mercury.cam.forecast.validator.ForecastValidator;
import com.inttra.mercury.cam.supply.persistence.SupplyDao;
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


public abstract class BookingNoticeTestFixture extends TestDataContext {
    private final SeaportContinentEnricher seaportContinentEnricher = new SeaportContinentEnricher(new CachingCountryToContinentService(carrierServiceClientMock));
    protected SupplyDao supplyDaoUpd = mock(SupplyDao.class);
    protected BookingNoticeDao bookingNoticeDao = mock(BookingNoticeDao.class);
    protected ContractDao contractDao = mock(ContractDao.class);
    protected ForecastDao forecastDaoUpd = mock(ForecastDao.class);
    private final InttraSecurityContext userContext = new InttraSecurityContext(() -> user);
    private AuditService auditService = new AuditService(clock, userContext);
    private BookingNoticeValidator bookingNoticeValidator = new BookingNoticeValidator(geographyClientMock, networkParticipantClientMock);
    private BookingNoticeSubmitterService bookingNoticeService = new
            BookingNoticeSubmitterService(bookingNoticeValidator, auditService, mock(BookingNoticeMatcher.class), bookingNoticeDao, Runnable::run);
    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .setTestContainerFactory(new GrizzlyWebTestContainerFactory())
            .addProvider(new AuthValueFactoryProvider.Binder<>(User.class))
            .addProvider(new OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator(credentials -> Optional.of(user))
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addResource(new BookingNoticeResource(bookingNoticeService, new ResponseHandler()))
            .build();
    private ContainerTypeService containerTypeService = new ContainerTypeService(networkParticipantClientMock);
    private TerminatingStateBookingAllocationRule terminatingStateBookingAllocationRule = new TerminatingStateBookingAllocationRule();
    private INTTRAConfirmBookingAllocationRule inttraConfirmBookingAllocationRule =
            new INTTRAConfirmBookingAllocationRule(containerTypeService);
    private ExternalConfirmRequestBookingAllocationRule externalConfirmRequestBookingAllocationRule = new ExternalConfirmRequestBookingAllocationRule(containerTypeService);
    private ExternalConfirmAmendBookingAllocationRule externalConfirmAmendBookingAllocationRule = new ExternalConfirmAmendBookingAllocationRule(containerTypeService);

    private BookingAllocationService bookingAllocationService = new BookingAllocationService(
            terminatingStateBookingAllocationRule,
            inttraConfirmBookingAllocationRule,
            externalConfirmAmendBookingAllocationRule,
            externalConfirmRequestBookingAllocationRule
            );
    private ContractTrackerService contractTrackerService = mock(ContractTrackerService.class);
    private final ElasticSearchRepository elasticSearchRepository = mock(ElasticSearchRepository.class);
    protected final CustomerService customerService = new CustomerService(customerDao, networkParticipantClientMock, auditService, userContext, elasticSearchRepository);
    private ContractService contractService = new ContractService(contractDao, auditService, networkParticipantClientMock, contractTrackerService, customerService);
    private SupplyExternalDataCollector supplyExternalDataCollector = new SupplyExternalDataCollector(networkParticipantClientMock, carrierServiceClientMock, contractService, geographyClientMock, userContext);
    private SupplyExternalDataValidator supplyExternalDataValidator = new SupplyExternalDataValidator(networkParticipantClientMock);
    private SupplyFactory supplyFactory = new SupplyFactory(auditService);
    private SupplyOutboundEnricher supplyPortOfLoadEnricher = mock(SupplyOutboundEnricher.class);
    protected SupplyService supplyService = new SupplyService(supplyDaoUpd,
            networkParticipantClientMock, supplyExternalDataCollector, supplyExternalDataValidator,
            supplyFactory, supplyPortOfLoadEnricher, contractTrackerService, auditService);
    private ForecastExternalDataReceiver externalDataReceiver = mock(ForecastExternalDataReceiver.class);
    private ForecastExternalDataValidator forecastExternalDataValidator = mock(ForecastExternalDataValidator.class);
    private ForecastEnricher forecastEnricher = mock(ForecastEnricher.class);
    private ForecastOutboundEnricher outboundForecastEnricher = new ForecastOutboundEnricher(seaportContinentEnricher, new AllocationPreferenceContractDatesEnricher());
    private ForecastValidator forecastValidator = new ForecastValidator(clock);
    protected ForecastService forecastService = new ForecastService(forecastDaoUpd, auditService, networkParticipantClientMock, externalDataReceiver, forecastExternalDataValidator, forecastEnricher, outboundForecastEnricher, contractTrackerService, forecastValidator);
    private AllocationCriteriaBuilder allocationCriteriaBuilder = new AllocationCriteriaBuilder(networkParticipantClientMock, geographyClientMock,
            containerTypeService, customerService);
    protected AllocationService allocationService = new AllocationService(supplyService, forecastService, new ForecastToRichAllocationsMapper(supplyDaoUpd), null, auditService);
    private AllocationMatchingService allocationMatchingService = new AllocationMatchingService(allocationService, allocationCriteriaBuilder, forecastService);
    private BookingNoticeMatcherHelper bookingNoticeMatcherHelper = new BookingNoticeMatcherHelper(allocationMatchingService, bookingNoticeDao,
            supplyService, contractService, networkParticipantClientMock);
    protected BookingNoticeMatcher bookingNoticeMatcher = new BookingNoticeMatcher(allocationMatchingService, bookingNoticeDao,
            bookingAllocationService, bookingNoticeMatcherHelper);
}
