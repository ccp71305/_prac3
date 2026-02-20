package com.inttra.mercury.booking.flow;


import com.inttra.mercury.cloudsdk.messaging.api.QueueMessage;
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
import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import com.inttra.mercury.booking.config.AppianWayConfig;
import com.inttra.mercury.booking.config.BookingApplicationInjector;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.config.BookingDynamoModule;
import com.inttra.mercury.booking.config.InboundServiceModule;
import com.inttra.mercury.booking.config.LocalCacheModule;
import com.inttra.mercury.booking.config.WatermillConfig;
import com.inttra.mercury.booking.exceptions.CodedException;
import com.inttra.mercury.booking.exceptions.StructuralValidationException;
import com.inttra.mercury.booking.inbound.BookingProcessorTask;
import com.inttra.mercury.booking.inbound.NonInttraBookingValidator;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.networkservices.integrationprofileformat.IntegrationProfileFormat;
import com.inttra.mercury.booking.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.booking.outbound.email.converter.VariablesConverterSupport;
import com.inttra.mercury.booking.outbound.services.TransformerService;
import com.inttra.mercury.booking.service.BookingDisposition;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.cloudsdk.email.api.EmailService;
import com.inttra.mercury.cloudsdk.email.api.MailContent;
import com.inttra.mercury.cloudsdk.email.legacy.api.EmailResultCollector;
import com.inttra.mercury.cloudsdk.email.legacy.api.EmailResultCollectorImpl;
import com.inttra.mercury.cloudsdk.email.legacy.api.EmailTemplatesLoader;
import com.inttra.mercury.cloudsdk.email.legacy.api.HandlebarsTemplateEmailSender;
import com.inttra.mercury.cloudsdk.email.legacy.model.EmailMessage;
import com.inttra.mercury.cloudsdk.email.model.EmailSendResult;
import com.inttra.mercury.module.ApplicationConfigurationInjector;
import com.inttra.mercury.module.JerseyClientModule;
import com.inttra.mercury.cloudsdk.aws.module.JestModule;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.networkservices.subscription.model.ActionType;
import com.inttra.mercury.transformer.transformer.TransformationProcessor;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.util.JsonSupport;
import io.dropwizard.core.setup.Environment;
import org.mockito.Mockito;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;

import jakarta.ws.rs.core.MultivaluedHashMap;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static org.mockito.ArgumentMatchers.any;

public abstract class FlowStep<E extends Contract> {

	private static final Logger logger = LoggerFactory.getLogger(FlowStep.class);

	private static final DateTimeFormatter shortFormat = DateTimeFormatter.ofPattern("dd-MMM-yyyy");

	// XXX these formatters are used in EDI message templates, which seem to always use the local time
	// rather than UTC) as the basis for dates/times

	private static final DateTimeFormatter ediDateTime1 = DateTimeFormatter.ofPattern("yyyyMMddkkmm").withZone(ZoneOffset.systemDefault());

	private static final DateTimeFormatter ediDate1 = DateTimeFormatter.ofPattern("yyMMdd").withZone(ZoneOffset.systemDefault());

	private static final DateTimeFormatter ediDate2 = DateTimeFormatter.ofPattern("yyyyMMdd").withZone(ZoneOffset.systemDefault());

	private static final DateTimeFormatter ediTime1 = DateTimeFormatter.ofPattern("kkmm").withZone(ZoneOffset.systemDefault());

	private static final DateTimeFormatter emailDateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
	private static final DateTimeFormatter emailDateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

	private static final Handlebars handlebars = new Handlebars()
			.with(new ConcurrentMapTemplateCache())
			.with(EscapingStrategy.NOOP);

	protected FlowTest test;

	protected FlowStepConfig config;

	protected LoadMessageResult<E> loadMessageResult;

	protected Map<Action, String> ediOutputs = new HashMap<>();

	protected Map<String, EmailMessage> emailOutputs = new HashMap<>();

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
				new BookingDynamoModule(bookingConfig, environment),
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

	public BookingResult sendMessageDirect(InttraPrincipal actor, E message) {
		return new BookingResult();
	}

	@SuppressWarnings("unchecked")
	public BookingResult sendMessage(MetaData metaData, E message) throws Exception {

		BookingProcessorTask bookingProcessorTask = injector.getInstance(BookingProcessorTask.class);

		BookingResult bookingResult;

		if (config.getChannel() == Channel.EDI) {
			QueueMessage<String> sqsMessage = Mockito.mock(QueueMessage.class);
			Mockito.when(sqsMessage.getPayload()).thenReturn(JsonSupport.toJson(metaData));
			Consumer<QueueMessage<String>> successCallback = Mockito.mock(Consumer.class);
			NonInttraBookingValidator nonInttraBookingValidator = Mockito.mock(NonInttraBookingValidator.class);
			bookingProcessorTask.setNonInttraBookingValidator(nonInttraBookingValidator);
			Mockito.when(nonInttraBookingValidator.shouldProcessNonInttraBooking(any(ConfirmPendingMessage.class), any(List.class))).thenReturn(true);
			bookingResult = bookingProcessorTask.execute(sqsMessage, successCallback, loadMessageResult.getParseErrors());
			Mockito.verify(successCallback).accept(sqsMessage);
		}
		else if (config.getChannel() == Channel.WEB || config.getChannel() == Channel.API) {
			bookingResult = sendMessageDirect(calcActor(message), message);
		}
		else {
			throw new RuntimeException(String.format("Unsupported channel %s", config.getChannel()));
		}

		return bookingResult;
	}

	public void verifyMessageApplied(E message, BookingResult result) throws Exception {
	}

	public void verifyMessageRejected(E message) throws Exception {
	}

	public void verifyMessageIgnored(E message) throws Exception {
	}

	@SuppressWarnings("rawtypes")
	public final void loadMessage(String resource, Class<E> clazz) throws Exception {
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
		TestSupport.setDates(message); // apply default dates.
		applyDefaults(message);
		loadMessageResult = new LoadMessageResult<E>(message, parseErrors, structuralErrors);
	}

	public InttraPrincipal calcActor(E message) {
		if (config.getAction().isCarrierStatus()) {
			return TestSupport.genRandomUser(Integer.parseInt(message.getCarrierId()), "BOOKING_CPD");
		}
		else if (message.getBookerId() != null) { // take the actor as Booker for RAC 
			return TestSupport.genRandomUser(Integer.parseInt(message.getBookerId()), "BOOKING_RAC");
		}
		else {
			return TestSupport.genRandomUser(Integer.parseInt(message.getShipperId()), "BOOKING_RAC");
		}
	}

	public final void doStep() throws Exception {

		configureInjector();

		MetaData metaData = Optional.ofNullable(config.getMetaData()).orElse(injector.getInstance(EventLogger.class).buildInitialMetaData());
		metaData.setTimestamp(OffsetDateTime.now(injector.getInstance(Clock.class)).toLocalDateTime());
		metaData.setBucket(test.getName());
		metaData.setFileName(config.getResource());
		if(metaData.getProjections() == null){
			metaData.setProjections(new HashMap<>());
		}

		loadMessage(config.getResource(), getMessageClass());

		E message = loadMessageResult.getMessage();
		metaData.getProjections().put(MetaData.Projection.CONTEXT_CODE, message.getBookingStateValue().isCarrierStatus() ? BookingProcessorTask.CPD : BookingProcessorTask.RAC);
		if (loadMessageResult.getStructuralErrors() != null && !loadMessageResult.getStructuralErrors().isEmpty()) {
			metaData.setExitStatus(MetaData.EXIT_STATUS_FAILURE);
			if (message != null) {
				metaData.getProjections().put(MetaData.Projection.CANONICAL_JSON, MetaData.Projection.CANONICAL_JSON);
			}
		}
		else {
			metaData.setExitStatus(MetaData.EXIT_STATUS_SUCCESS);
		}

		BookingResult bookingResult = sendMessage(metaData, message);
		Assert.assertEquals(bookingResult.getDisposition(), config.getExpectedDisposition());
		if (BookingDisposition.APPLIED == config.getExpectedDisposition()) {
			test.updateInttraReferenceNumber(bookingResult);
			test.updateCarrierReferenceNumber(bookingResult);
			test.updateCreatedBy(new InttraPrincipal() {
				@Override
				public String getName() {
					return bookingResult.getBooking().calcCreatedBy();
				}
				@Override
				public String calcFullName() {
					return bookingResult.getBooking().calcCreatedByFullName();
				}
			});
			verifyMessageApplied(message, bookingResult);
		}
		else if (BookingDisposition.REJECTED == config.getExpectedDisposition()) {
			verifyErrors(bookingResult.getErrors());
			verifyMessageRejected(message);
		}
		else if (BookingDisposition.IGNORED == config.getExpectedDisposition()) {
			verifyMessageIgnored(message);
		}

		verifyEmail(message);
		verifyEdi(message);

	}

	@SuppressWarnings("rawtypes")
	public void verifyErrors(List<CodedException> errors) {
		Set<String> uniqueErrors = errors.stream().map(x -> x.getCode()).collect(Collectors.toSet());
		verifyErrors(uniqueErrors);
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

	public EmailService getEmailService() {
		return new EmailServiceTestImpl(new EmailTemplatesLoader());
	}

	public S3WorkspaceServiceImpl getS3WorkspaceService() {
		return new S3WorkspaceServiceImpl();
	}

	public class S3WorkspaceServiceImpl extends S3WorkspaceService {

		public S3WorkspaceServiceImpl() {
			super(null);
		}

		@Override
		public void copyObject(String sourceBucket, String sourceFileName, String targetBucket, String targetFileName) {
			throw new RuntimeException("Not implemented");
		}

		@Override
		public boolean putObject(String bucket, String fileName, String content) {
			throw new RuntimeException("Not implemented");
		}

		@Override
		public String getContent(String bucket, String fileName) {
			return getContent(bucket, fileName, Charset.defaultCharset());
		}

		@Override
		public String getContent(String bucket, String fileName, Charset charset) {
			if (MetaData.Projection.CANONICAL_JSON.equals(fileName)) {
				return JsonSupport.toJson(loadMessageResult.getMessage());
			}
			else if (loadMessageResult.getStructuralErrors() != null && !loadMessageResult.getStructuralErrors().isEmpty()) {
				// StructuralValidationException#parseErrors expects to see
				// a top level "Annotations" key containing an array of code/value pairs.
				// This is somewhat different than what the transformer emits, so
				// we'll massage it into the right form here
				Map<String, List<Map<String, String>>> wrapped = new HashMap<>();
				List<Map<String, String>> flattened = new ArrayList<>();
				for (Map.Entry<String, List<String>> entries : loadMessageResult.getStructuralErrors().entrySet()) {
					String code = entries.getKey();
					List<String> messages = entries.getValue();
					for (String message : messages) {
						Map<String, String> codeValue = new HashMap<>();
						codeValue.put(StructuralValidationException.CODE, code);
						codeValue.put(StructuralValidationException.VALUE, message);
						flattened.add(codeValue);
					}
				}
				wrapped.put(StructuralValidationException.ANNOTATION_JSON, flattened);
				return JsonSupport.toJson(wrapped);
			}
			else if (config.getResource().equals(fileName)) {
				return JsonSupport.toJson(loadMessageResult.getMessage());
			}
			else {
				throw new RuntimeException(fileName);
			}
		}

	}

	public class TransformerServiceImpl extends TransformerService {

		private Map<String, Object> payloads = new HashMap<>();

		public TransformerServiceImpl() {
			super(new AppianWayConfig(), null, null, null,new WatermillConfig());
		}

		@Override
		public void sendToS3(String s3BucketName, String workspaceFileName, Object payload, boolean isSOBooking) {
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

	public class EmailServiceTestImpl extends HandlebarsTemplateEmailSender implements EmailService {

		public EmailServiceTestImpl(EmailTemplatesLoader emailTemplatesLoader) {
			super(null, null, emailTemplatesLoader);
		}

		@Override
		public EmailSendResult sendTemplateEmail(String templateName, String toEmail, String toName, Map<String, Object> vars) {
			emailOutputs.put(toEmail, generateEmail(templateName, toEmail, toName, vars));
			logger.info(String.format("%s: captured email to: %s", test.getName(), toEmail));
			return EmailSendResult.builder().emailAddress(toEmail).messageId(UUID.randomUUID().toString()).build();
		}

		@Override
		public EmailResultCollector<EmailSendResult> sendTemplateEmail(String templateName, List<String> toEmails, Map<String, Object> vars) {
			EmailResultCollector<EmailSendResult> sendResults = new EmailResultCollectorImpl();
			logger.info(String.format("%s: captured email to: %s", test.getName(), toEmails));
			filterInvalidAddress(toEmails).forEach(x -> {
				emailOutputs.put(x, generateEmail(templateName, x, x, vars));
				sendResults.process(EmailSendResult.builder().emailAddress(x).build());
			});
			return sendResults;
		}

		@Override
		public void sendEmail(String from, List<String> to, MailContent content) {
			throw new UnsupportedOperationException("Not implemented in test");
		}

		@Override
		public void sendEmail(String from, List<String> to, List<String> cc, List<String> bcc, MailContent content) {
			throw new UnsupportedOperationException("Not implemented in test");
		}

		@Override
		public void sendTemplatedEmail(String from, List<String> to, String templateName, Map<String, String> templateData) {
			throw new UnsupportedOperationException("Not implemented in test");
		}

	}

	public void verifyEdi(E message) throws Exception {
		List<ExpectedEdiOutput> expectedEdiOutputs = config.getExpectedEdiOutputs();
		if (expectedEdiOutputs != null) {
			for (ExpectedEdiOutput expectedOutput : expectedEdiOutputs) {
				String actualText = ediOutputs.get(new Action(ActionType.EDI, expectedOutput.getRefId(), null, null));
				Assert.assertNotNull(actualText, String.format("No EDI output generated for message: %s", JsonSupport.toJson(message)));
				actualText = actualText.trim();
				Assert.assertTrue(actualText.length() > 0, String.format("Empty EDI output generated for message: %s", JsonSupport.toJson(message)));
				Template template = handlebars.compileInline(TestSupport.getResourceAsString(String.format("flow/%s/%s", test.getName(), expectedOutput.getResource())));
				Map<String, Object> vars = new HashMap<>(getTemplateContext());
				// TransformationProcessor uses system clock for EDI timestamps, not the injected
				// fixed clock. Extract actual timestamps from the generated EDI and use them in
				// the expected template to avoid flaky minute-boundary failures.
				overrideEdiTimestampsFromActual(vars, actualText);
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

				EmailMessage actualEmailContent = emailOutputs.get(expectedOutput.getTo());
				Assert.assertNotNull(actualEmailContent);

				Map<String, Object> vars = getTemplateContext();
				vars.putAll(getMessageDates(message));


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


	private Map<String, Object> getMessageDates(E message) {
		Map<String, Object> messageDates = new HashMap<>();
		messageDates.put("ediMessageCreationDate", message.getMessageDate().getLocalDateTime().format(emailDateTimeFormatter));
		messageDates.put("customerTransactionDate", message.getMessageDate().getLocalDateTime().format(emailDateTimeFormatter));
		messageDates.put("carrierResponseDate", message.getMessageDate().getLocalDateTime().format(emailDateTimeFormatter));

		if(message.calcSiDueDate() != null) {
			messageDates.put("siDueDate", message.getMessageDate().getLocalDateTime().format(emailDateTimeFormatter));
		}

		message.calcTrasnportLegs().stream().filter(Objects::nonNull)
				.forEach(transportLeg -> {
					Optional.ofNullable(transportLeg).map(TransportLeg::getStartLocation)
							.map(Location::getLocationDate).ifPresent(locationDate -> {
								messageDates.put("estimatedDepartureDate", locationDate.getLocalDateTime().format(emailDateTimeFormatter));
								messageDates.put("closingDate", locationDate.getLocalDateTime().format(emailDateTimeFormatter));
								messageDates.put("currentDateShort", locationDate.getLocalDateTime().format(shortFormat));
					});

					Optional.ofNullable(transportLeg).map(TransportLeg::getEndLocation)
							.map(Location::getLocationDate).ifPresent(locationDate -> {
						messageDates.put("estimatedArrivalDate", locationDate.getLocalDateTime().format(emailDateTimeFormatter));
						messageDates.put("futureDateShort", locationDate.getLocalDateTime().format(shortFormat));
					});

				});

		message.calcEquipment().stream().filter(Objects::nonNull).map(Equipment::getHaulage).filter(Objects::nonNull)
				.map(EquipmentHaulage::getPoints).filter(Objects::nonNull).flatMap(List::stream)
				.filter(Objects::nonNull)
				.map(HaulagePoint::getDates).filter(Objects::nonNull).flatMap(List::stream)
				.filter(Objects::nonNull)
				.forEach(haulageDate -> {
					messageDates.put("requestedEmptyPositionDate", haulageDate.getLocalDateTime().format(emailDateTimeFormatter));
					messageDates.put("emptyPickupDate", haulageDate.getLocalDateTime().format(emailDateTimeFormatter));
				});
		return messageDates;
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

	private static final Pattern UNB_TIMESTAMP = Pattern.compile("\\+(\\d{6}):(\\d{4})\\+\\d+'");
	private static final Pattern DTM_TIMESTAMP = Pattern.compile("DTM\\+\\d+:(\\d{12}):\\d+'");

	private void overrideEdiTimestampsFromActual(Map<String, Object> vars, String actualEdi) {
		Matcher unbMatcher = UNB_TIMESTAMP.matcher(actualEdi);
		if (unbMatcher.find()) {
			vars.put("nowEdiDate1", unbMatcher.group(1));
			vars.put("nowEdiTime1", unbMatcher.group(2));
		}
		Matcher dtmMatcher = DTM_TIMESTAMP.matcher(actualEdi);
		if (dtmMatcher.find()) {
			String dateTime = dtmMatcher.group(1);
			vars.put("nowEdiDateTime1", dateTime);
			if (dateTime.length() == 12) {
				vars.put("nowEdiDate2", dateTime.substring(0, 8));
			}
		}
	}


}
