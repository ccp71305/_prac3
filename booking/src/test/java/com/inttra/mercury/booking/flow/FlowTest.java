package com.inttra.mercury.booking.flow;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.FixedTimeUTCClockModule;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.config.BookingApplicationInjector;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.networkservices.integrationprofileformat.IntegrationProfileFormatServiceImpl;
import com.inttra.mercury.booking.networkservices.subscription.SubscriptionServiceImpl;
import com.inttra.mercury.booking.outbound.services.OutboundServiceImpl;
import com.inttra.mercury.booking.outbound.services.TransformerService;
import com.inttra.mercury.booking.service.BookingLocator;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.email.module.EmailSenderModule;
import com.inttra.mercury.email.service.EmailTemplatesLoader;
import com.inttra.mercury.email.service.TemplateEmailSender;
import com.inttra.mercury.module.ApplicationConfigurationInjector;
import com.inttra.mercury.module.JerseyClientModule;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Clock;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
public class FlowTest extends AbstractIntegrationTest {
	
	private static final Logger logger = LoggerFactory.getLogger(FlowTest.class);
	
	private static final ObjectMapper objectMapper = new ObjectMapper(new YAMLFactory());
	
	@Getter
	private String name;
	
	private FlowConfig config;
	
	@Getter
	private String inttraReferenceNumber;	
	
	private Injector injector;
	
	// configured on a step-by-step basis
	
	private OutboundServiceImpl outboundService;
	
	private SubscriptionServiceImpl originalSubscriptionService;
	
	private TemplateEmailSender originalTemplateEmailSender;
	
	private TransformerService originalTransformerService;
	
	public FlowTest(String config) throws JsonMappingException, IOException {
		Path path = Paths.get(config);
		this.name = String.valueOf(path.getName(path.getNameCount() - 2));
		this.config = objectMapper.readValue(TestSupport.getResource(config), FlowConfig.class);
	}
	
	@Override
	public String toString() {
		return name;
	}
	
	@BeforeMethod(groups={"integration"})
	public void setUp() {
		// initialization of the jersey client silently fails with a "metric
		// already exists" error related to some configuration that has already
		// happened in InttraServer, so clear these since we don't care
		getServerEnvironment().metrics().removeMatching((a, b) -> true);
		injector = Guice.createInjector(
				new JerseyClientModule(getServerConfig(), getServerEnvironment()),
				new FixedTimeUTCClockModule(),
				new FlowTestModule(config.getDefaults()),
				new EmailSenderModule(getServerConfig().getEmailSenderConfig(), getServerEnvironment()),
				new ApplicationConfigurationInjector<BookingConfig>(getServerConfig(), BookingConfig.class),
				new BookingApplicationInjector(getServerConfig(), getServerEnvironment()));
		outboundService = injector.getInstance(OutboundServiceImpl.class);
		originalSubscriptionService = outboundService.getSubscriptionService();
		originalTemplateEmailSender = outboundService.getOutboundEmailSender().getTemplateEmailSender();
		originalTransformerService = outboundService.getTransformerService();
		outboundService.setImmediate(true);
	}
	
	@AfterMethod(groups={"integration"})
	public void tearDown() {
		outboundService.setImmediate(false);
		outboundService.setTransformerService(originalTransformerService);
		outboundService.getOutboundEmailSender().setTemplateEmailSender(originalTemplateEmailSender);
		outboundService.setSubscriptionService(originalSubscriptionService);
	}
	
	private void configureOutbound(FlowStep<?> step) {
		outboundService.setTransformerService(step.getTransformerService());
		outboundService.getOutboundEmailSender().setTemplateEmailSender(step.getTemplateEmailSender(injector.getInstance(EmailTemplatesLoader.class)));
	}
	
	@Test(groups = { "integration" })
	public void doTest() throws Exception {

		List<FlowStep<?>> steps = config.getSteps()
				.stream()
				.map(x -> FlowStep.factory(this, x))
				.collect(Collectors.toList());
		
		for (FlowStep<?> step : steps) {
			configureOutbound(step);
			step.doStep();
		}
		
	}
	
	FlowDefaults getDefaults() {
		return config.getDefaults();
	}
	
	BookingService getBookingService() {
		return injector.getInstance(BookingService.class);
	}
	
	BookingLocator getBookingLocator() {
		return injector.getInstance(BookingLocator.class);
	}
	
	BookingDetailDao getBookingDetailDao() {
		return injector.getInstance(BookingDetailDao.class);
	}
	
	public boolean isEnabled() {
		return config.isEnabled();
	}
	
	SubscriptionServiceImpl getSubscriptionService() {
		return outboundService.getSubscriptionService();
	}
	
	IntegrationProfileFormatServiceImpl getIntegrationProfileFormatService() {
		return injector.getInstance(IntegrationProfileFormatServiceImpl.class);
	}
	
	OutboundServiceImpl getOutboundService() {
		return outboundService;
	}
	
	void updateInttraReferenceNumber(BookingResult result) {
		if (inttraReferenceNumber == null || !inttraReferenceNumber.equals(result.getBooking().getInttraReferenceNumber())) {
			inttraReferenceNumber = result.getBooking().getInttraReferenceNumber();
			logger.info(String.format("INTTRA reference for this booking is %s", inttraReferenceNumber));
		}
	}
	
	String getCarrierReferenceNumber() {
		return config.getDefaults().getCarrierReferenceNumber();
	}
	
	String getShipperReferenceNumber() {
		return config.getDefaults().getShipperReferenceNumber(); 
	}
	
	String getShipmentId() {
		return config.getDefaults().getShipmentId();
	}
	
	Clock getClock() {
		return injector.getInstance(Clock.class);
	}
	
}
