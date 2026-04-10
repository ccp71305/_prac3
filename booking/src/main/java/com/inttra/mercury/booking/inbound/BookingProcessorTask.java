package com.inttra.mercury.booking.inbound;

import com.codahale.metrics.annotation.Timed;
import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.deser.BeanDeserializerModifier;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.google.common.util.concurrent.UncheckedExecutionException;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.carrierrule.model.ValidationType;
import com.inttra.mercury.booking.common.event.Event;
import com.inttra.mercury.booking.common.event.EventGenerator;
import com.inttra.mercury.booking.common.event.EventLogger;
import com.inttra.mercury.booking.common.messaging.SQSClient;
import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.elasticsearch.IndexedBooking;
import com.inttra.mercury.booking.exceptions.AuthorizationException;
import com.inttra.mercury.booking.exceptions.BookingNotFoundException;
import com.inttra.mercury.booking.exceptions.CodedException;
import com.inttra.mercury.booking.exceptions.InternalException;
import com.inttra.mercury.booking.exceptions.ResolutionException;
import com.inttra.mercury.booking.exceptions.StateTransitionException;
import com.inttra.mercury.booking.exceptions.StructuralValidationException;
import com.inttra.mercury.booking.exceptions.TransformationException;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.validation.EnumDeserializer;
import com.inttra.mercury.booking.inbound.confirmation.validation.NumberDeserializer;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingResponseType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.booking.outbound.model.ValidationMessage;
import com.inttra.mercury.booking.outbound.services.OutboundService;
import com.inttra.mercury.booking.resources.BookingExceptionMapper;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.booking.service.BookingValidationException;
import com.inttra.mercury.booking.service.PartyLocator;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.cloudsdk.messaging.api.QueueMessage;
import com.inttra.mercury.util.CollectionSupport;
import jakarta.inject.Named;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.core.MultivaluedHashMap;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Processes the message, gets the file from S3 and maps it to canonical Schedule Object POJO
 */
@Singleton
@Slf4j
public class BookingProcessorTask {
    public static final String RAC = "requestBooking";
    public static final String CPD = "confirmBooking";
    protected static final String EDI_CLIENT = "BOOKING_ADMIN";
    private static final String INTTRA_ID = "1000";
    private static final Charset CHARSET_UTF8 = StandardCharsets.UTF_8;
    private static final long INTTRAREF_SEED_VALUE = 2 *1000 *1000 *1000L;

    private S3WorkspaceService s3WorkspaceService;
    private BookingService bookingService;
    private PartyLocator partyLocator;
    private OutboundService outboundService;
    private MigrationLogic migrationLogic;
    private EventLogger eventLogger;
    final ExecutorService executor;
	private BookingConfig bookingConfig;
    private NonInttraBookingValidator nonInttraBookingValidator;
	private SQSClient sqsClient;
	public static final String ERROR_213002 = "213002";
	public static final String ERROR_215053 = "215053";
	public static final String ERROR_000304 = "000304";
	
	public static final MessageSupport messages = new MessageSupport("BookingState");
	
	public static final String NETWORK_RETRY_FAILURE_SEARCH_STRING = "Could not connect / retrieve";

    //Convenience for tests.
    public BookingProcessorTask(S3WorkspaceService s3WorkspaceService, BookingService bookingService,
                                PartyLocator partyLocator, OutboundService outboundService,
                                EventLogger eventLogger, MigrationLogic migrationLogic, BookingConfig config, 
								NonInttraBookingValidator nonInttraBookingValidator,SQSClient sqsClient) {
        this(s3WorkspaceService, bookingService, partyLocator, outboundService, eventLogger,
            Executors.newSingleThreadExecutor(), migrationLogic, config, nonInttraBookingValidator,sqsClient);
    }

    @Inject
    public BookingProcessorTask(S3WorkspaceService s3WorkspaceService, BookingService bookingService,
                                PartyLocator partyLocator, OutboundService outboundService, EventLogger eventLogger,
                                @Named("processor") ExecutorService executorService, MigrationLogic migrationLogic,
								BookingConfig config,
								NonInttraBookingValidator nonInttraBookingValidator, SQSClient sqsClient) {
        this.s3WorkspaceService = s3WorkspaceService;
        this.bookingService = bookingService;
        this.partyLocator = partyLocator;
        this.outboundService = outboundService;
        this.eventLogger = eventLogger;
        this.executor = executorService;
        this.migrationLogic = migrationLogic;
        this.bookingConfig = config;
        this.nonInttraBookingValidator = nonInttraBookingValidator;
		this.sqsClient = sqsClient;
    }

    @Timed
	public Future<?> process(List<QueueMessage<String>> messages, Consumer<QueueMessage<String>> successCallback) {
        return executor.submit(() -> {execute(messages, successCallback);});
    }

	boolean shouldProcess(ConfirmPendingMessage carrierRequest) {

		long inttraRefAsNumber;
		try {
			inttraRefAsNumber = Long.parseLong(carrierRequest.getInttraReference());
		} catch (NumberFormatException nfe) {
			return false;
		}
		if (inttraRefAsNumber < INTTRAREF_SEED_VALUE) {
			log.info(String.format("Ignoring legacy booking with INTTRA reference %s", carrierRequest.getInttraReference()));
			return false;
        }

        return true;
    }

	private void routeToBookingBridge(MetaData metaData) {
		if(null != metaData && metaData.getProjections()!= null
				&& StringUtils.isNotBlank(metaData.getProjections().get(MetaData.Projection.XLOG_ID))) {
			sendToSqs(metaData, bookingConfig.getBookingBridgeSQS());
			log.info("Routed To Booking Bridge. Workflow Id : ", Booking.getWorkflowId(metaData));
		}
	}

	@Timed
    public BookingResult execute(QueueMessage<String> message, Consumer<QueueMessage<String>> successCallback) {
    	return execute(message, successCallback, new ArrayList<ValidationError>());
    }
    
    @Timed
    public BookingResult execute(QueueMessage<String> message, Consumer<QueueMessage<String>> successCallback, List<ValidationError> errors) {
    	MetaData metaData = null;
    	Event inbound = null;
    	boolean success = true;
		boolean reprocessInbFailure = false;
    	Map<String, String> tokens = new HashMap<>();
    	tokens.put(EventGenerator.TOKEN_IGNORED, "false");
    	try {
    		metaData = Json.fromJsonString(message.getPayload(), MetaData.class);
    		String bucketName = metaData.getBucket();
    		String fileName = metaData.getFileName();
    		String responseString;
    		String annotations = "";

    		inbound = eventLogger.logStartRunEventWithMessage(metaData,"-inbound");
    		log.debug("Metadata: " + Json.toJsonString(metaData));
    		String contextCode = metaData.getProjections().get(MetaData.Projection.CONTEXT_CODE);
    		log.debug("ContextCode: " + contextCode);
		    String inboundS3FileName = metaData.getProjections().get(MetaData.Projection.INBOUND_S3_FILENAME);
		    String canonicalJsonFile = metaData.getProjections().get(MetaData.Projection.CANONICAL_JSON);
		    log.info("InboundS3FileName for workflowId {} = {}", Booking.getWorkflowId(metaData),inboundS3FileName);
		    log.info("CanonicalJsonFile for workflowId {} = {}", Booking.getWorkflowId(metaData),canonicalJsonFile);

    		Boolean isStructuralError = metaData.getExitStatus() != null && metaData.getExitStatus().equals(MetaData.EXIT_STATUS_FAILURE);

    		if (isStructuralError) {
    			annotations = s3WorkspaceService.getContent(bucketName, fileName, CHARSET_UTF8);
    			log.info("Annotations for workflowId {} : {}", Booking.getWorkflowId(metaData), annotations);

    			String canonicalKey = metaData.getProjections().get(MetaData.Projection.CANONICAL_JSON);
				if (canonicalKey == null) {
					throw new TransformationException("Contivo Map failed with no output JSON", annotations);
				}
    			responseString = s3WorkspaceService.getContent(bucketName, canonicalKey, CHARSET_UTF8);
    			log.info("ResponseString for workflowId {} : {}", Booking.getWorkflowId(metaData),responseString);
    		} else {
    			responseString = s3WorkspaceService.getContent(bucketName, fileName, CHARSET_UTF8);
    			log.info("S3WorkspaceService.getContent() for bucketName = {}, filenName = {} is = {}", bucketName, fileName, responseString);
    		}

    		/**
    		 * The below code relies on the fact that Cancel/Decline are subsets of BookingRequestContract/PendingConfirmContract
    		 * respectively. If this is no longer the case this should be reworked to catch
    		 * parse exception thrown from Json.fromJsonString method and then serialize Cancel/Decline
    		 */
    		switch (contextCode) {
    		case RAC:
    			return executeRAC(metaData, tokens, annotations, contextCode, isStructuralError, responseString, errors);
    		case CPD:
    			return executeCPD(metaData, message, tokens, annotations, contextCode, isStructuralError, responseString, errors);
    		default:
    			throw new InternalException(("Unrecognized context code: " + responseString));
    		}
    	} catch (TransformationException e) {
			log.error("Transformation exception for workflowId {} : Message : {}", Booking.getWorkflowId(metaData),e.getMessage(), e);
			outboundService.processTransformationErrors(e.parseErrors(), metaData);
			return new BookingResult(e.parseErrors()
					.entrySet()
					.stream()
					.map(kv -> new CodedExceptionImpl(kv.getKey(), null))
					.collect(Collectors.toList()));
		} catch (StructuralValidationException e) {
    		log.error("Edi Validation Exception occurred in processing message with workflowId {} :",Booking.getWorkflowId(metaData), e);
    		outboundService.processBusinessErrors(e.getContract(), null, e.parseErrors(), metaData);
    		return new BookingResult(e.parseErrors()
    				.entrySet()
    				.stream()
    				.map(kv -> new CodedExceptionImpl(kv.getKey(), null))
    				.collect(Collectors.toList()));
    	} catch (AuthorizationException e) {
    		log.error("Authorization Exception occurred in processing message with workflowId {} :",Booking.getWorkflowId(metaData), e);
    		outboundService.processBusinessErrors(e.getContract(), e.getEnrichedAttributes(), codedToResponse(e), metaData);
    		return new BookingResult(CollectionSupport.list(e));
    	} catch (BookingNotFoundException e) {
    		log.error("Booking Not Found Exception occurred in processing message with workflowId {} :",Booking.getWorkflowId(metaData), e);
    		outboundService.processBusinessErrors(e.getContract(), e.getEnrichedAttributes(), codedToResponse(e), metaData);
    		return new BookingResult(CollectionSupport.list(e));
    	} catch (ResolutionException e) {
    		log.error("Resolution Exception occurred in processing message with workflowId {} :",Booking.getWorkflowId(metaData), e);
    		outboundService.processBusinessErrors(e.getContract(), e.getEnrichedAttributes(), codedToResponse(e), metaData);
    		success = false;
    		return new BookingResult(CollectionSupport.list(e));
    	} catch (BookingValidationException e) {
    		log.error("Validation Exception occurred in processing message with workflowId {} " ,Booking.getWorkflowId(metaData), e);
    		outboundService.processBusinessErrors(e.getContract(), e.getEnrichedAttributes(),
    				ValidationError.validationErrorsToResponse(e.getErrors()), metaData);
    		return new BookingResult(e.getErrors().stream().map(x -> new CodedExceptionImpl(x.getCode(), x.getMessage())).collect(Collectors.toList()));
    	} catch (StateTransitionException e) {
    		log.error("State Transition exception for workflowId {}, exception message is {} :", Booking.getWorkflowId(metaData), e.getMessage());
    		outboundService.processBusinessErrors(e.getContract(), e.getEnrichedAttributes(), codedToResponse(e), metaData);
    		return new BookingResult(CollectionSupport.list(e));
    	} catch (InternalException e) {
			log.error("InternalException occurred for workflowId {} :",Booking.getWorkflowId(metaData), e);
    		log.error(e.getMessage());
		    reprocessInbFailure = logExceptionDetails(e, metaData);
    		success = false;
    		outboundService.processInternalError(e.getContract(), e, metaData);
    		return new BookingResult(CollectionSupport.list(new CodedExceptionImpl(BookingExceptionMapper.CODE_000200, e.getMessage())));
    	} catch (Exception e) {
    		log.error("Unexpected exception occurred for workflowId {}  :",Booking.getWorkflowId(metaData), e);
		    reprocessInbFailure = logExceptionDetails(e, metaData);
    		success = false;
    		InternalException internalException = new InternalException("Unexpected exception occurred.", e);
    		outboundService.processInternalError(null, internalException, metaData);
    		return new BookingResult(CollectionSupport.list(new CodedExceptionImpl(BookingExceptionMapper.CODE_000200, e.getMessage())));
    	} finally {
    		try {
    			eventLogger.logCloseRunEvent(inbound, metaData, success, tokens);
    		} finally {
    			// Errors count as processed, no reason to retry message.
			    // except Network API failures
			    if(!reprocessInbFailure) {
					// delete the message from SQS if it is not retryable
				    successCallback.accept(message);
			    }else{
				    /** 
				     * In production, during EDI Inbound processing, we can encounter an InternalException or UncheckedExecutionException, due to Network API failing from "HTTP 502 Bad Gateway" even after 5 capped exponential retries.
				     * In such cases, the <code>reprocessInbFailure</code> flag will be evaluated to true and 
				     * the inbound EDI message will remain in SQS for automatic re-processing (not deleted) 
				     * 
				     * After the visibility timeout of 2 min, another Consumer thread will then pick up this message from the SQS.  This will give additional opportunities for the message to get auto re-processed and not cause an Inbound failure.
				     * 
				     */
					log.info("Message not deleted. Will be retried by a consumer thread after visibility timeout. Filename = {}, Message id = {}, Workflow id = {}", 
							metaData.getFileName(),
							metaData.getMessageId(),
							metaData.getWorkflowId());
			    }
    		}
    	}
    }

	private boolean logExceptionDetails(Exception ex, MetaData metadata){
		boolean retVal = false;
		if(metadata != null) {
			String messageId = metadata.getMessageId();
			String workflowId = metadata.getWorkflowId();
			String rootWorkFlowId = metadata.getRootWorkflowId();

			String rawMsg = ex.getMessage();

			Optional<String> inbS3fnameOpt = metadata.getProjections().entrySet().stream()
					.filter(x -> x.getKey().equalsIgnoreCase("inboundS3FileName"))
					.map(x -> x.getValue())
					.findFirst();
			Optional<String> mftOpt = metadata.getProjections().entrySet().stream()
					.filter(x -> x.getKey().equalsIgnoreCase("mftId"))
					.map(x -> x.getValue())
					.findFirst();
			Optional<String> ediOpt = metadata.getProjections().entrySet().stream()
					.filter(x -> x.getKey().equalsIgnoreCase("ediId"))
					.map(x -> x.getValue())
					.findFirst();
			Optional<String> ipIdOpt = metadata.getProjections().entrySet().stream()
					.filter(x -> x.getKey().equalsIgnoreCase("integrationProfileId"))
					.map(x -> x.getValue())
					.findFirst();
			Optional<String> contextCodeOpt = metadata.getProjections().entrySet().stream()
					.filter(x -> x.getKey().equalsIgnoreCase("contextCode"))
					.map(x -> x.getValue())
					.findFirst();
			log.info("Exception details to determine if this is a Network API failure, and if this should be retried :");
			log.error("Exception message = {}", rawMsg);
			log.error("Context code = {}", (contextCodeOpt.isPresent() ? contextCodeOpt.get() : ""));
			log.error("Message id = {}, Inbound S3 file = {}", messageId, (inbS3fnameOpt.isPresent() ? inbS3fnameOpt.get() : ""));
			log.error("FTP id = {}, EDI id = {}", (mftOpt.isPresent() ? mftOpt.get() : ""), (ediOpt.isPresent() ? ediOpt.get() : ""));
			log.error("Workflow id = {}, Root workflow id = {}", workflowId, rootWorkFlowId);

			if (ex instanceof InternalException) {
				/**
				 * Network API calls exhausted after 5 retries and NetworkServiceClient throws InternalException
				 */
				final String parsedMessage = ex.getMessage();
				final Throwable lastException = ((InternalException) ex).getException();

				log.error("InternalException message for workflowId {} = {}",Booking.getWorkflowId(metadata), parsedMessage);

				if (lastException != null) {
					log.error("Nested exception message for workflowId {} for InternalException = {}",Booking.getWorkflowId(metadata), lastException.getMessage()); // this is usually "HTTP 502 Bad Gateway"
				}
				//search string is "Could not connect / retrieve"
				if (exceptionPredicate(parsedMessage, x -> x.contains(NETWORK_RETRY_FAILURE_SEARCH_STRING))) {
					retVal = true;
				}
			}

			if (ex instanceof UncheckedExecutionException) {

				// Guava cache re-throws as UncheckedExecutionException and wraps the InternalException thrown by NetworkServiceClient as the cause 
				// when NetworkServiceClient fails to connect to Network API  
				final String parsedMessage = ex.getMessage();
				final Throwable lastException = ex.getCause();

				log.error("UncheckedExecutionException message for workflowId {} = {}", Booking.getWorkflowId(metadata),parsedMessage);

				if (lastException != null) {
					// Could not connect / retrieve " + path  + " from network after " +maxRetries + " retries.
					log.error("Nested exception message for UncheckedExecutionException for workflowId {} = {}",Booking.getWorkflowId(metadata), lastException.getMessage());
					if (exceptionPredicate(lastException.getMessage(), x -> x.contains(NETWORK_RETRY_FAILURE_SEARCH_STRING))) {
						retVal = true;
					}
				}
			}
		}else{
			log.info("MetaData is null");
		}
		return retVal;
	}
	
	private boolean exceptionPredicate(String exceptionString, Predicate<String> predicateFilter){
		return predicateFilter.test(exceptionString);
	}
	
    private BookingResult executeRAC(MetaData metaData, Map<String, String> tokens, String annotations, String contextCode, boolean isStructuralError, String responseString, List<ValidationError> errors) throws Exception {
    	BookingRequestContract customerRequest = customDeserialize(BookingRequestContract.class, responseString, errors);
		if (Channel.DESKTOP != customerRequest.getChannel()) {
			customerRequest.setChannel(Channel.EDI);
		}
    	//throw error if State is missing
    	if(customerRequest.getBookingStateValue() == null) {
		    String message = ValidationError.builder(messages, ERROR_000304).build().calcDefaultMessage();
		    throw new ResolutionException(ERROR_000304, message);
    	}

		if(customerRequest.getBookingStateValue() == BookingState.REQUEST
				&& StringUtils.isNotBlank(customerRequest.getInttraReference())) {
			customerRequest.setInttraReference(null);
			customerRequest.setReferences(customerRequest.getReferences()
					.stream()
					.filter(r ->r.getReferenceType() != BRReferenceType.INTTRAReferenceNumber)
					.collect(Collectors.toList()));
		}

    	// exit for legacy bookings
    	if (!migrationLogic.isRACMigrated(customerRequest)) {
			// route for legacy bookings
			routeToBookingBridge(metaData);
    		tokens.put(EventGenerator.TOKEN_IGNORED, "true");
    		return new BookingResult();
    	}

    	switch (customerRequest.getBookingStateValue()) {
    	case REQUEST:
    		//Throw error for struct validations
    		if (isStructuralError || !errors.isEmpty()) {
    			throw new StructuralValidationException(responseString, annotations, errors, customerRequest);
    		}
    		return applyService(customerRequest, PartyRole.Booker, bookingService::request, BookingState.REQUEST, metaData);
    	case AMEND:
    		//Throw error for struct validations
    		if (isStructuralError || !errors.isEmpty()) {
    			throw new StructuralValidationException(responseString, annotations, errors, customerRequest);
    		}
    		return applyService(customerRequest, PartyRole.Booker, bookingService::amend, BookingState.AMEND, metaData);
    	case CANCEL:
    		errors.clear();
    		CancelMessage cancelMessage = customDeserialize(CancelMessage.class, responseString, errors);
    		//Throw error for struct validations
    		if (isStructuralError || !errors.isEmpty()) {
    			throw new StructuralValidationException(responseString, annotations, errors, cancelMessage);
    		}

    		return applyService(cancelMessage, PartyRole.Booker, bookingService::cancel, BookingState.CANCEL, metaData);
    	default:
			log.error("InternalException - valid booking customer state not found for workflowId: {}",Booking.getWorkflowId(metaData));
    		throw new InternalException("In context: " + contextCode +
    				", unrecognized message: " + responseString);
    	}

    }

    private BookingResult executeCPD(MetaData metaData, QueueMessage<String> message, Map<String, String> tokens, String annotations, String contextCode, boolean isStructuralError, String responseString, List<ValidationError> errors) throws Exception {
    	ConfirmPendingMessage carrierRequest = customDeserialize(ConfirmPendingMessage.class, responseString, errors);

	    //throw error if State is missing
	    if(carrierRequest.getBookingState() == null) {
		    String errMsg = ValidationError.builder(messages, ERROR_000304).build().calcDefaultMessage();
		    throw new ResolutionException(ERROR_000304, errMsg);
	    }
		
		// throw exception if carrier party is missing in CPD 
		if (carrierRequest.getCarrier() == null 
			|| partyLocator.resolveCarrier(carrierRequest.getCarrier()) == null
			|| partyLocator.resolveCarrier(carrierRequest.getCarrier()).getPartyINTTRACompanyId() == null) {
			
			String errMsg = ValidationError.builder(messages,ERROR_215053).build().calcDefaultMessage();
			throw new ResolutionException(ERROR_215053, errMsg);
			
		}
    	carrierRequest.setChannel(Channel.EDI);
    	
		if (carrierRequest.getInttraReference() == null) {
			// this could be a true NIB or a split reconfirm of an INTTRA booking 
			// do the check for split reconfirm of an INTTRA booking
			List<IndexedBooking> indexedBookings = nonInttraBookingValidator.checkforCarrierIdAndCarrierReference(carrierRequest);
			boolean inttraSplitReconfirm = isInttraSplitReconfirm(indexedBookings);
			log.info("OCBN check result to verify if message was an INTTRA split reconfirm was {} for workflowId {} ",inttraSplitReconfirm,Booking.getWorkflowId(metaData));
			// check here if a NIB message is to be processed   
			if (shouldProcessNonInttraBooking(carrierRequest, indexedBookings)) {
				// NIB booking is enabled and Carrier is also enabled. 
				// However, it is a true NIB only when the message is not an INTTRA split re-confirm 
				if(!inttraSplitReconfirm) {
					// place holder to separate inttra and non-inttra processing. 
					// Set the metadata projection attribute for NIB to true 
					
					// NIB bookings will not be processed if Response Type code (4343) = "AJ" (Pending)
					if (carrierRequest.getBookingResponseType() == BookingResponseType.Pending) {
						throw new StateTransitionException(ERROR_213002,
							messages.resolveMessage(ERROR_213002, MessageSupport.newELContext("toState", BookingResponseType.Pending)),
							carrierRequest, null);
					}
					
					metaData.getProjections().put(MetaData.Projection.IS_NON_INTTRA_BOOKING, String.valueOf(Boolean.TRUE));
					log.info("Proceed to process non-inttra booking for Carrier for workflowId {}",Booking.getWorkflowId(metaData));
					// metaData object is already updated with IS_NON_INTTRA_BOOKING projection above;
					// QueueMessage is immutable, so we no longer call message.setBody() here.
					if (identityIsInttra()) {
						// TODO redirect to NIB SQS to separate NIB and INTTRA booking processing - separate story
					}
				}
			} else {
				// NIB flag is not enabled or the given carrier is not enabled for cloud processing
				// or a core booking with matching carrier and cbn was found
				// we should only IGNORE and bypass processing if true NIB 
				// An INTTRA split reconfirm should proceed 
				//if(!inttraSplitReconfirm) {
					log.info("NIB confirm message is ignored for processing as NIB processing flag " +
							"is false and/or Carrier is not enabled for NIB processing in cloud and/or " +
							"matching core booking was found for workflowId {}",Booking.getWorkflowId(metaData));
					routeToBookingBridge(metaData);//ION-9209
					tokens.put(EventGenerator.TOKEN_IGNORED, "true");
					return new BookingResult();
				//}
			}
		} else {
			// keep existing check for InttraRef 
			if (!shouldProcess(carrierRequest)) {
				// route for legacy bookings
				routeToBookingBridge(metaData);
				tokens.put(EventGenerator.TOKEN_IGNORED, "true");
				return new BookingResult();
			}
		}
	
		log.info("Received AWS booking response with InttraRef {} for workflowId {}" , carrierRequest.getInttraReference()
				,Booking.getWorkflowId(metaData));
    	
    	switch (carrierRequest.getBookingState()) {
    	case CONFIRM:
    		//Throw error for struct validations
    		if (isStructuralError || !errors.isEmpty()) {
    			throw new StructuralValidationException(responseString, annotations, errors, carrierRequest);
    		}
    		return applyService(carrierRequest, PartyRole.Carrier, bookingService::confirm, BookingState.CONFIRM, metaData);
    	case PENDING:
    		//Throw error for struct validations
    		if (isStructuralError || !errors.isEmpty()) {
    			throw new StructuralValidationException(responseString, annotations, errors, carrierRequest);
    		}
    		return applyService(carrierRequest, PartyRole.Carrier, bookingService::pending, BookingState.PENDING, metaData);
    	case REPLACE:
    		errors.clear();
    		DeclineReplaceMessage replaceMessage = customDeserialize(DeclineReplaceMessage.class, responseString, errors);
    		//Throw error for struct validations
    		if (isStructuralError || !errors.isEmpty()) {
    			throw new StructuralValidationException(responseString, annotations, errors, replaceMessage);
    		}
    		return applyService(replaceMessage, PartyRole.Carrier, bookingService::replace, BookingState.REPLACE, metaData);
    	case DECLINE:
    		errors.clear();
    		DeclineReplaceMessage declineMessage = customDeserialize(DeclineReplaceMessage.class, responseString, errors);
    		//Throw error for struct validations
    		if (isStructuralError || !errors.isEmpty()) {
    			throw new StructuralValidationException(responseString, annotations, errors, declineMessage);
    		}
    		return applyService(declineMessage, PartyRole.Carrier, bookingService::decline, BookingState.DECLINE, metaData);
    	default:
    		throw new InternalException("In context: " + contextCode +
    				", unrecognized message: " + responseString);
    	}

    }

	private boolean isInttraSplitReconfirm(List<IndexedBooking> indexedBookings) {
		if(indexedBookings == null || indexedBookings.isEmpty()) {
			return false;
		} else {
			// if any of the booking is a NIB booking then it is NOT an INTTRA split reconfirm
			return !indexedBookings.stream()
					.anyMatch(ib -> ib.isNonInttraBooking());
		}
	}
    
    boolean shouldProcessNonInttraBooking(ConfirmPendingMessage carrierRequest, List<IndexedBooking> indexedBookings) {    	
		return nonInttraBookingValidator.shouldProcessNonInttraBooking(carrierRequest, indexedBookings);			
	}
	
	private boolean identityIsInttra() { 
		if (bookingConfig != null) {
			return ("INTTRA".equals(bookingConfig.getBookingAppIdentity()));
		} else {
			log.info("Please configure a valid identity. Accepted values are 'INTTRA' and 'NON_INTTRA' ");
			return false;
		}    	
	}
    
    @Timed
    public void execute(List<QueueMessage<String>> messages, Consumer<QueueMessage<String>> successCallback) {
    	log.debug("Processing Messages: ");
    	if (messages != null && !messages.isEmpty()) {
    		for (QueueMessage<String> message : messages) {
    			try {
    				execute(message, successCallback);
    			} catch (Exception e) {
    				log.error(String.format("Error handling message %s with receipt handle %s: %s", message.getMessageId(), message.getReceiptHandle(), e.toString()), e);
    			}
    		}
    	}
    }

    public static <T extends Contract> Client calcPrincipal(PartyLocator partyLocator, PartyRole role, T message) {
        Client principal = Client.builder().clientId(EDI_CLIENT).build();

        if (message.getTransactionContact() != null) {
            if (message.getTransactionContact().getEmails() != null
                    && message.getTransactionContact().getEmails().size() > 0) {
                principal.setCreatedBy(message.getTransactionContact().getEmails().get(0));
            }
            principal.setClientName(message.getTransactionContact().getName());
        }

		Party party;
		if(PartyRole.Carrier == role) {
			party = partyLocator.resolveCarrier(message.getParty(role));
		} else {
			party = partyLocator.resolveParty(message.getParty(role), INTTRA_ID);
		}
        if (party == null || StringUtils.isBlank(party.getPartyId())) {
            log.error("No submitter found.");
            throw new RuntimeException("No submitter found.");
        }
        principal.setCompanyId(Integer.parseInt(party.getPartyId()));
        principal.setCompanyName(party.getPartyName());
        return principal;
    }
    
    private <T extends Contract> BookingResult applyService(T message, PartyRole role,
                                                   BookingServiceFunction<T> service, BookingState validState, MetaData metaData) {
        Client principal = calcPrincipal(partyLocator, role, message);

        // Take channel value from EDI, or if value empty then fallback on default
        if (message.getChannel() == null) {
            message.setChannel(Channel.EDI);
        }
        final BookingResult result = service.accept(principal, message, metaData);
        return result;
    }

    protected <T> T convertFromJson(String json, Class<T> type) {
        return Json.fromJsonString(json, type);
    }

    @FunctionalInterface
    public interface BookingServiceFunction<T extends Contract> {
        BookingResult accept(InttraPrincipal t, T u, MetaData m);
    }

    public static <T extends CodedException> MultivaluedHashMap<String, ValidationMessage> codedToResponse(CodedException coded) {
        MultivaluedHashMap<String, ValidationMessage> errors = new MultivaluedHashMap<>(1);
		ValidationMessage vaidationMessage = ValidationMessage.builder().
				message(coded.getMessage()).
				messageType(ValidationType.ERROR.getValidationType()).
				messageCode(coded.getCode()).
				build();
        errors.putSingle(coded.getCode(), vaidationMessage);
        return errors;
    }

	public static <T> T customDeserialize(Class<T> contractType, @NotNull String receivedMessage, List<ValidationError> errors) throws IOException {
        // TODO : Optimize object mapper instantiation since it is a heavy object
        JsonFactory factory = new JsonFactory();
        ObjectMapper mapper = new ObjectMapper();
        SimpleModule simpleModule = new SimpleModule();
        simpleModule.setDeserializerModifier(new BeanDeserializerModifier() {
            @Override
            public JsonDeserializer<?> modifyEnumDeserializer(DeserializationConfig config,
                                                              JavaType type,
                                                              BeanDescription beanDescription,
                                                              JsonDeserializer<?> deserializer) {
				return new EnumDeserializer(beanDescription.getBeanClass(), errors);
            }

            @Override
            public JsonDeserializer<?> modifyDeserializer(DeserializationConfig config,
                                                          BeanDescription beanDescription,
                                                          JsonDeserializer<?> deserializer) {
                if ( "int".equalsIgnoreCase(beanDescription.getBeanClass().getName())
						|| "long".equalsIgnoreCase(beanDescription.getBeanClass().getName())
						|| "double".equalsIgnoreCase(beanDescription.getBeanClass().getName())
						|| beanDescription.getBeanClass() == Integer.class
                        || beanDescription.getBeanClass() == Double.class
                        || beanDescription.getBeanClass() == Long.class) {
                    return new NumberDeserializer(beanDescription.getBeanClass(), errors);
                }
                return deserializer;
            }
        });
        mapper.registerModule(simpleModule);
		factory.setCodec(mapper);
        JsonParser parser = factory.createParser(receivedMessage);
        return mapper.readValue(parser, contractType);
    }

	@Data
	@AllArgsConstructor
	private static final class CodedExceptionImpl implements CodedException {
		private String code;
		private String message;
	}
	
	// For FlowTest mocking
	public void setNonInttraBookingValidator(NonInttraBookingValidator nonInttraBookingValidator) {
		this.nonInttraBookingValidator = nonInttraBookingValidator;
	}


	public void sendToSqs(MetaData metaData,
						  String sqsUrl) {
		try {
			String metadataStr = Json.toJsonString(metaData);
			log.debug("Send metadata to SQS.");
			log.debug("metadata:" + metadataStr);
			sqsClient.sendMessage(sqsUrl, metadataStr);

		} catch (Exception ex) {
			throw ex;
		}
	}
	
}