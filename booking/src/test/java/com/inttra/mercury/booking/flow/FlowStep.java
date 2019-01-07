package com.inttra.mercury.booking.flow;

import com.github.difflib.DiffUtils;
import com.github.difflib.UnifiedDiffUtils;
import com.github.difflib.patch.Patch;
import com.github.jknack.handlebars.EscapingStrategy;
import com.github.jknack.handlebars.Handlebars;
import com.github.jknack.handlebars.Template;
import com.github.jknack.handlebars.cache.ConcurrentMapTemplateCache;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Module;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.FixedTimeUTCClockModule;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.common.event.EventLogger;
import com.inttra.mercury.booking.config.AppianWayConfig;
import com.inttra.mercury.booking.config.BookingApplicationInjector;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.config.InboundServiceModule;
import com.inttra.mercury.booking.config.LocalCacheModule;
import com.inttra.mercury.booking.exceptions.BookingNotFoundException;
import com.inttra.mercury.booking.exceptions.ResolutionException;
import com.inttra.mercury.booking.exceptions.StructuralValidationException;
import com.inttra.mercury.booking.inbound.BookingProcessorTask;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.integrationprofileformat.IntegrationProfileFormat;
import com.inttra.mercury.booking.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.networkservices.subscription.model.ActionType;
import com.inttra.mercury.booking.outbound.email.converter.VariablesConverterSupport;
import com.inttra.mercury.booking.outbound.services.OutboundService;
import com.inttra.mercury.booking.outbound.services.TransformerService;
import com.inttra.mercury.booking.service.BookingDisposition;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingValidationException;
import com.inttra.mercury.booking.service.PartyLocator;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.email.model.EmailContent;
import com.inttra.mercury.email.model.EmailSendResult;
import com.inttra.mercury.email.service.EmailTemplatesLoader;
import com.inttra.mercury.email.service.HandlebarsTemplateEmailSender;
import com.inttra.mercury.module.ApplicationConfigurationInjector;
import com.inttra.mercury.module.JerseyClientModule;
import com.inttra.mercury.module.JestModule;
import com.inttra.mercury.transformer.transformer.TransformationProcessor;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.util.JsonSupport;

import java.nio.charset.Charset;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.ws.rs.core.MultivaluedHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;

import io.dropwizard.setup.Environment;

public abstract class FlowStep<E extends Contract> {

	private static final Logger logger = LoggerFactory.getLogger(FlowStep.class);
	
	private static final DateTimeFormatter shortFormat = DateTimeFormatter.ofPattern("dd-MMM-yyyy");

	// XXX these formatters are used in EDI message templates, which seem to always use the local time
	// rather than UTC) as the basis for dates/times
	
	private static final DateTimeFormatter ediDateTime1 = DateTimeFormatter.ofPattern("yyyyMMddkkmm").withZone(ZoneOffset.systemDefault());
	
	private static final DateTimeFormatter ediDate1 = DateTimeFormatter.ofPattern("yyMMdd").withZone(ZoneOffset.systemDefault());

	private static final DateTimeFormatter ediDate2 = DateTimeFormatter.ofPattern("yyyyMMdd").withZone(ZoneOffset.systemDefault());

	private static final DateTimeFormatter ediTime1 = DateTimeFormatter.ofPattern("kkmm").withZone(ZoneOffset.systemDefault());
	
	private static final Handlebars handlebars = new Handlebars()
	        .with(new ConcurrentMapTemplateCache())
	        .with(EscapingStrategy.NOOP);
	
	protected FlowTest test;
	
	protected FlowStepConfig config;
	
	protected Map<Action, String> ediOutputs = new HashMap<>();
	
	protected Map<String, EmailContent> emailOutputs = new HashMap<>();
	
	protected Injector injector;
	
	public FlowStep(FlowTest test, FlowStepConfig config) {
		this.test = test;
		this.config = config;
	}

	public void configureInjector() {
		// initialization of the jersey client silently fails with a "metric
		// already exists" error related to some configuration that has already
		// happened in InttraServer, so clear these since we don't care
		FlowTest.getServerEnvironment().metrics().removeMatching((a, b) -> true);
		BookingConfig bookingConfig = FlowTest.getServerConfig();
		Environment environment = FlowTest.getServerEnvironment();
		List<Module> modules = CollectionSupport.list(
				new JerseyClientModule(bookingConfig, environment),
				new FixedTimeUTCClockModule(),
				new FlowDefaultsModule(test.getDefaults()),
				new FlowTestModule(this),
				new InboundServiceModule(environment),
				new JestModule(bookingConfig.getElasticsearchConfig()),
				new ApplicationConfigurationInjector<BookingConfig>(bookingConfig, BookingConfig.class),
				new LocalCacheModule(environment),
				new BookingApplicationInjector(bookingConfig, environment));
		logger.info(String.format("Configuring injector with modules: %s", modules));
		injector = Guice.createInjector(modules);
	}

	public static final FlowStep<?> factory(FlowTest test, FlowStepConfig config) {
		BookingState action = config.getAction();
		switch (action) {
		case REQUEST:
			return new RequestFlowStep(test, config);
		case AMEND:
			return new AmendFlowStep(test, config);
		case PENDING:
			return new PendingFlowStep(test, config);
		case CONFIRM:
			return new ConfirmFlowStep(test, config);
		case DECLINE:
			return new DeclineFlowStep(test, config);
		case CANCEL:
			return new CancelFlowStep(test, config);
		case REPLACE:
			return new ReplaceFlowStep(test, config);
		default:
			throw new IllegalArgumentException(String.format("Unsupported action %s", action));
		}
	}
	
	public void applyDefaults(E message) {
	}

	public abstract Class<E> getMessageClass();
	
	public abstract BookingResult sendMessage(InttraPrincipal actor, E message) throws Exception;
	
	public void verifyMessageApplied(InttraPrincipal actor, E message, BookingResult result) throws Exception {
	}
	
	public void verifyMessageRejected(InttraPrincipal actor, E message) throws Exception {
	}
	
	@SuppressWarnings("rawtypes")
	public final LoadMessageResult<E> loadMessage(String resource, Class<E> clazz) throws Exception {
		Assert.assertNotNull(resource);
		Assert.assertNotNull(clazz);
		String fullPath = String.format("flow/%s/%s", test.getName(), resource);
		logger.info(String.format("Sending message %s", fullPath));
		List<ValidationError> parseErrors = new ArrayList<ValidationError>();
		MultivaluedHashMap<String, String> structuralErrors = new MultivaluedHashMap<>();
		String text;
		if (resource.endsWith("json")) {
			text = TestSupport.getResourceAsString(fullPath);
		}
		else if (resource.endsWith("txt")) {
			text = TestSupport.getEdiContractResourceAsString(fullPath, clazz, Charset.defaultCharset());
			structuralErrors = TestSupport.doStructuralValidation(fullPath, clazz, Charset.defaultCharset());
		}
		else {
			throw new IllegalArgumentException(String.format("Unknown resource format for %s", resource));
		}
		
		Template template = handlebars.compileInline(text);
		Map<String, Object> vars = getTemplateContext();
		String processedText = template.apply(vars).trim();
	
		E message = BookingProcessorTask.customDeserialize(clazz, processedText, parseErrors);
		return new LoadMessageResult<E>(message, parseErrors, structuralErrors);
	}
	
	public InttraPrincipal calcActor(E message) {
		if (config.getChannel() == Channel.EDI) {
			return BookingProcessorTask.calcPrincipal(injector.getInstance(PartyLocator.class), 
					config.getAction().isCarrierStatus() ? PartyRole.Carrier : PartyRole.Booker, 
					message);
		}
		else {
			if (config.getAction().isCarrierStatus()) {
				return TestSupport.genRandomUser(Integer.parseInt(message.getCarrierId()), "BOOKING_CPD");
			}
			else if (message.getShipperId() != null) {
				return TestSupport.genRandomUser(Integer.parseInt(message.getShipperId()), "BOOKING_RAC");
			}
			else {
				return TestSupport.genRandomUser(Integer.parseInt(message.getBookerId()), "BOOKING_RAC");
			}
		}
	}
	
	public final void doStep() throws Exception {
		configureInjector();
		LoadMessageResult<E> loadMessageResult = loadMessage(config.getResource(), getMessageClass());
		E message = loadMessageResult.getMessage();
		applyDefaults(message);
		InttraPrincipal actor = calcActor(message);
		MetaData metaData = Optional.ofNullable(config.getMetaData()).orElse(injector.getInstance(EventLogger.class).buildInitialMetaData());
		metaData.setTimestamp(OffsetDateTime.now(injector.getInstance(Clock.class)).toLocalDateTime());
		try {
			if (!loadMessageResult.getStructuralErrors().isEmpty()) {
				throw new StructuralValidationException("loadMessage", null, message);
			}
			if (!loadMessageResult.getParseErrors().isEmpty()) {
				throw new BookingValidationException("loadMessage", loadMessageResult.getParseErrors(), message, null);
			}
			BookingResult bookingResult = sendMessage(actor, message);
			Assert.assertEquals(bookingResult.getDisposition(), config.getExpectedDisposition());
			if (BookingDisposition.APPLIED == config.getExpectedDisposition()) {
				test.updateInttraReferenceNumber(bookingResult);
				test.updateCarrierReferenceNumber(bookingResult);
				test.updateCreatedBy(actor);
				verifyMessageApplied(actor, message, bookingResult);
			}
		}
		catch (StructuralValidationException e) {
			Assert.assertEquals(BookingDisposition.REJECTED, config.getExpectedDisposition(), String.valueOf(loadMessageResult.getStructuralErrors()));
			verifyErrors(loadMessageResult.getStructuralErrors());
			verifyMessageRejected(actor, message);
			injector.getInstance(OutboundService.class).processBusinessErrors(message, null, loadMessageResult.getStructuralErrors(), metaData);
		}
		catch (BookingValidationException e) {
			Assert.assertEquals(BookingDisposition.REJECTED, config.getExpectedDisposition(), String.valueOf(e.getErrors()));
			verifyErrors(e.getErrors());
			verifyMessageRejected(actor, message);
			injector.getInstance(OutboundService.class).processBusinessErrors(e.getContract(), e.getEnrichedAttributes(), BookingProcessorTask.validationErrorsToResponse(e.getErrors()), metaData);
		}
		catch (BookingNotFoundException e) {
			Assert.assertEquals(BookingDisposition.REJECTED, config.getExpectedDisposition(), String.valueOf(e));
			verifyErrors(CollectionSupport.set(e.getCode()));
			verifyMessageRejected(actor, message);
			injector.getInstance(OutboundService.class).processBusinessErrors(e.getContract(), e.getEnrichedAttributes(), BookingProcessorTask.codedToResponse(e), metaData);
		}
		catch (ResolutionException e) {
			Assert.assertEquals(BookingDisposition.REJECTED, config.getExpectedDisposition(), String.valueOf(e));
			verifyErrors(CollectionSupport.set(e.getCode()));
			verifyMessageRejected(actor, message);
			injector.getInstance(OutboundService.class).processBusinessErrors(e.getContract(), e.getEnrichedAttributes(), BookingProcessorTask.codedToResponse(e), metaData);
		}
		verifyEmail(message);
		verifyEdi(message);
	}

	@SuppressWarnings("rawtypes")
	public void verifyErrors(List<ValidationError> errors) {
		Set<String> uniqueErrors = errors.stream().map(x -> x.getCode()).collect(Collectors.toSet());
		verifyErrors(uniqueErrors);
	}
	
	private void verifyErrors(MultivaluedHashMap<String, ?> errors) {
		verifyErrors(errors.keySet());
	}
	
	private void verifyErrors(Set<String> uniqueErrors) {
		if (config.getExpectedErrors() != null) {
			Set<String> expectedErrors = new HashSet<String>(config.getExpectedErrors());
			Assert.assertEquals(uniqueErrors, expectedErrors);
		}
		logger.info(String.format("Found validation errors: %s", uniqueErrors));

	}
	
	public TransformerService getTransformerService() {
		return new TransformerServiceImpl();
	}
	
	public HandlebarsTemplateEmailSender getTemplateEmailSender(EmailTemplatesLoader emailTemplatesLoader) {
		return new TemplateEmailSenderImpl(emailTemplatesLoader);
	}

	public class TransformerServiceImpl extends TransformerService {
		
		private Map<String, Object> payloads = new HashMap<>();
				
		public TransformerServiceImpl() {
			super(new AppianWayConfig(), null, null);
		}

		@Override
	    public void sendToS3(String s3BucketName, String workspaceFileName, Object payload) {
			payloads.put(workspaceFileName, payload);
		}
		
		@Override
		public void sendToSqs(MetaData metaData, String sqsUrl, Action action) {
			IntegrationProfileFormatService service = injector.getInstance(IntegrationProfileFormatService.class);
			IntegrationProfileFormat format = service.getIntegrationProfileFormat(action.getRefId());
			Map<String, String> supplement = Optional.ofNullable(format)
					.map(x -> x.getIntegrationProfileFormatAttributes())
					.orElse(Collections.emptyList())
					.stream()
					.collect(Collectors.toMap(x -> x.getCode(), x -> x.getValue()));
			Object payload = payloads.get(metaData.getFileName());
			try {
				String edi = new TransformationProcessor(null).transform(format.getTransformer(), new String[] { JsonSupport.toJson(supplement), JsonSupport.toJson(payload) });
				ediOutputs.put(action, edi);
				logger.info(String.format("%s: captured EDI message for action %s", test.getName(), action));
			}
			catch (Exception e) {
				throw new RuntimeException(e);
			}
		}
	}
	
	public class TemplateEmailSenderImpl extends HandlebarsTemplateEmailSender {
		
		public TemplateEmailSenderImpl(EmailTemplatesLoader emailTemplatesLoader) {
			super(null, null, emailTemplatesLoader);
		}

		@Override
		public EmailSendResult sendTemplateEmail(String templateName, String toEmail, String toName, Map<String, Object> vars) {
			emailOutputs.put(toEmail, generateEmail(templateName, toEmail, toName, vars));
			logger.info(String.format("%s: captured email to: %s", test.getName(), toEmail));
			return EmailSendResult.builder().emailAddress(toEmail).messageId(UUID.randomUUID().toString()).build();
		}

		@Override
		public void sendTemplateEmail(String templateName, List<String> toEmails, Map<String, Object> vars) {
			logger.info(String.format("%s: captured email to: %s", test.getName(), toEmails));
			filterInvalidAddress(toEmails).forEach(x -> emailOutputs.put(x, generateEmail(templateName, x, x, vars)));
		}
		
	}
	
	public void verifyEdi(E message) throws Exception {
		List<ExpectedEdiOutput> expectedEdiOutputs = config.getExpectedEdiOutputs();
		if (expectedEdiOutputs != null) {
			for (ExpectedEdiOutput expectedOutput : expectedEdiOutputs) {
				String actualText = ediOutputs.get(new Action(ActionType.EDI, expectedOutput.getRefId()));
				Assert.assertNotNull(actualText, String.format("No EDI output generated for message: %s", JsonSupport.toJson(message)));
				actualText = actualText.trim();
				Assert.assertTrue(actualText.length() > 0, String.format("Empty EDI output generated for message: %s", JsonSupport.toJson(message)));
				Template template = handlebars.compileInline(TestSupport.getResourceAsString(String.format("flow/%s/%s", test.getName(), expectedOutput.getResource())));
				Map<String, Object> vars = getTemplateContext();
				String expectedText = template.apply(vars).trim();
				Patch<String> p = DiffUtils.diff(
						Arrays.asList(expectedText.split("(\r\n|\r|\n)", -1)),
						Arrays.asList(actualText.split("(\r\n|\r|\n)", -1)));
				if (!p.getDeltas().isEmpty()) {
					logger.error(String.valueOf(UnifiedDiffUtils.generateUnifiedDiff("Expected", "Actual", Arrays.asList(expectedText.split("(\r\n|\r|\n)", -1)), p, 0)));
				}
				Assert.assertEquals(actualText, expectedText);
			}
		}
	}
	
	public void verifyEmail(E message) throws Exception {
		List<ExpectedEmailOutput> expectedEmailOutputs = config.getExpectedEmailOutputs();
		if (expectedEmailOutputs != null) {
			for (ExpectedEmailOutput expectedOutput : expectedEmailOutputs) {

				EmailContent actualEmailContent = emailOutputs.get(expectedOutput.getTo());
				Assert.assertNotNull(actualEmailContent);
				
				Map<String, Object> vars = getTemplateContext();
				
				if (expectedOutput.getSubject() != null) {
					Template subjectTemplate = handlebars.compileInline(expectedOutput.getSubject());
					String actualSubject = actualEmailContent.getSubject();
					String expectedSubject = subjectTemplate.apply(vars).trim();
					Assert.assertEquals(actualSubject, expectedSubject);
				}

				if (expectedOutput.getTextResource() != null) {
					Template textTemplate = handlebars.compileInline(TestSupport.getResourceAsString(String.format("flow/%s/%s", test.getName(), expectedOutput.getTextResource().trim())));
					String actualText = actualEmailContent.getContentText().trim();
					String expectedText = textTemplate.apply(vars).trim();
					Patch<String> p = DiffUtils.diff(
							Arrays.asList(expectedText.split("(\r\n|\r|\n)", -1)),
							Arrays.asList(actualText.split("(\r\n|\r|\n)", -1)));
					if (!p.getDeltas().isEmpty()) {
						logger.error(String.valueOf(UnifiedDiffUtils.generateUnifiedDiff("Expected", "Actual", Arrays.asList(expectedText.split("(\r\n|\r|\n)", -1)), p, 0)));
					}
					Assert.assertEquals(actualText, expectedText);
				}

				if (expectedOutput.getHtmlResource() != null) {
					Template htmlTemplate = handlebars.compileInline(TestSupport.getResourceAsString(String.format("flow/%s/%s", test.getName(), expectedOutput.getHtmlResource())));
					String actualHtml = actualEmailContent.getContentHtml().trim();
					String expectedHtml = htmlTemplate.apply(vars).trim();
					Patch<String> p = DiffUtils.diff(
							Arrays.asList(expectedHtml.split("(\r\n|\r|\n)", -1)),
							Arrays.asList(actualHtml.split("(\r\n|\r|\n)", -1)));
					if (!p.getDeltas().isEmpty()) {
						logger.error(String.valueOf(UnifiedDiffUtils.generateUnifiedDiff("Expected", "Actual", Arrays.asList(expectedHtml.split("(\r\n|\r|\n)", -1)), p, 0)));
					}
					Assert.assertEquals(actualHtml, expectedHtml);
				}
			}
		}
	}
	
	String getCarrierReferenceNumber() {
		return test.getCarrierReferenceNumber();
	}
	
	Map<String, Object> getTemplateContext() {
		Clock clock = injector.getInstance(Clock.class);
		OffsetDateTime now = OffsetDateTime.now(clock);
		return CollectionSupport.map(
				"inttraReferenceNumber", test.getInttraReferenceNumber(),
				"originalInttraReferenceNumber", test.getOriginalInttraReferenceNumber(),
				"now", VariablesConverterSupport.generateProcessedTime(clock),
				// XXX dates generated by ValidationError use this pattern and all
				// seem to be local rather than UTC
				"nowShort", shortFormat.format(now.atZoneSameInstant(ZoneId.systemDefault())), 
				"nowEdiDateTime1", ediDateTime1.format(now),
				"nowEdiDate1", ediDate1.format(now),
				"nowEdiDate2", ediDate2.format(now),
				"nowEdiTime1", ediTime1.format(now));
		
		
	}


}
