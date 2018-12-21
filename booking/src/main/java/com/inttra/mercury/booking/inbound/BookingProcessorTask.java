package com.inttra.mercury.booking.inbound;

import com.amazonaws.services.sqs.model.Message;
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
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.common.event.Event;
import com.inttra.mercury.booking.common.event.EventGenerator;
import com.inttra.mercury.booking.common.event.EventLogger;
import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.exceptions.AuthorizationException;
import com.inttra.mercury.booking.exceptions.BookingNotFoundException;
import com.inttra.mercury.booking.exceptions.CodedException;
import com.inttra.mercury.booking.exceptions.InternalException;
import com.inttra.mercury.booking.exceptions.ResolutionException;
import com.inttra.mercury.booking.exceptions.StateTransitionException;
import com.inttra.mercury.booking.exceptions.StructuralValidationException;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.validation.EnumDeserializer;
import com.inttra.mercury.booking.inbound.confirmation.validation.NumberDeserializer;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.networkservices.Status;
import com.inttra.mercury.booking.outbound.services.OutboundService;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.booking.service.BookingValidationException;
import com.inttra.mercury.booking.service.PartyLocator;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.validation.ValidationError;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.inject.Named;
import javax.validation.constraints.NotNull;
import javax.ws.rs.core.MultivaluedHashMap;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Consumer;

/**
 * Processes the message, gets the file from S3 and maps it to Canonical Schedule Object POJO
 */
@Singleton
@Slf4j
public class BookingProcessorTask {
    protected static final String RAC = "requestBooking";
    protected static final String CPD = "confirmBooking";
    protected static final String EDI_CLIENT = "BOOKING_ADMIN";
    private static final String INTTRA_ID = "1000";
    private static final Charset CHARSET_UTF8 = Charset.forName("UTF-8");

    private S3WorkspaceService s3WorkspaceService;
    private BookingService bookingService;
    private PartyLocator partyLocator;
    private OutboundService outboundService;
    private MigrationLogic migrationLogic;
    private EventLogger eventLogger;
    final ExecutorService executor;
    private BookingConfig config;

    //Convenience for tests.
    public BookingProcessorTask(S3WorkspaceService s3WorkspaceService, BookingService bookingService,
                                PartyLocator partyLocator, OutboundService outboundService,
                                EventLogger eventLogger, MigrationLogic migrationLogic, BookingConfig config) {
        this(s3WorkspaceService, bookingService, partyLocator, outboundService, eventLogger,
            Executors.newSingleThreadExecutor(), migrationLogic, config);
    }

    @Inject
    public BookingProcessorTask(S3WorkspaceService s3WorkspaceService, BookingService bookingService,
                                PartyLocator partyLocator, OutboundService outboundService, EventLogger eventLogger,
                                @Named("processor") ExecutorService executorService, MigrationLogic migrationLogic, BookingConfig config) {
        this.s3WorkspaceService = s3WorkspaceService;
        this.bookingService = bookingService;
        this.partyLocator = partyLocator;
        this.outboundService = outboundService;
        this.eventLogger = eventLogger;
        this.executor = executorService;
        this.migrationLogic = migrationLogic;
        this.config = config;
    }

    @Timed
    public Future<?> process(List<Message> messages, Consumer<Message> successCallback) {
        return executor.submit(() -> {execute(messages, successCallback);});
    }

    boolean shouldProcess(ConfirmPendingMessage carrierRequest) {
        if (carrierRequest.getInttraReference() == null) {
            return isNonInttraProcessingEnabled();
        }
        else if (carrierRequest.getInttraReference().length() < 11) {
            // exit for legacy bookings
        	log.info(String.format("Ignoring legacy booking with INTTRA reference %s", carrierRequest.getInttraReference()));
        	return false;
        }
        return true;
    }

    private boolean isNonInttraProcessingEnabled() {
        if (config != null) {

            return Boolean.valueOf(config.getNonInttraEnabled());
        } else {
            log.info("Please configure a valid choice for non-Inttra processing.");
            return false;
        }
    }

    @Timed
    private void execute(List<Message> messages, Consumer<Message> successCallback) {
        log.debug("Processing Messages: ");
        if (messages != null && !messages.isEmpty()) {
            for (Message message : messages) {
                MetaData metaData = null;
                Event inbound = null;
                boolean success = true;
                Map<String, String> tokens = new HashMap<>();
                tokens.put(EventGenerator.TOKEN_IGNORED, "false");
                try {
                    metaData = Json.fromJsonString(message.getBody(), MetaData.class);
                    String bucketName = metaData.getBucket();
                    String fileName = metaData.getFileName();
                    String responseString;
                    String annotations = "";

                    inbound = eventLogger.logStartRunEvent(metaData,"-inbound");
                    log.debug("Metadata: " + Json.toJsonString(metaData));
                    String contextCode = metaData.getProjections().get(MetaData.Projection.CONTEXT_CODE);
                    log.debug("ContextCode: " + contextCode);

                    Boolean isStructuralError = metaData.getExitStatus() != null && metaData.getExitStatus().equals(MetaData.EXIT_STATUS_FAILURE);

                    if (isStructuralError) {
                        annotations = s3WorkspaceService.getContent(bucketName, fileName, CHARSET_UTF8);
                        log.debug("Annotations" + annotations);

                        String canonicalKey = metaData.getProjections().get(MetaData.Projection.CANONICAL_JSON);
                        if (canonicalKey == null) {
                            throw new InternalException("Structural Map failed with no output JSON",
                                    new StructuralValidationException("Structural Map Failed", annotations, null));
                        }
                        responseString = s3WorkspaceService.getContent(bucketName, canonicalKey, CHARSET_UTF8);
                        log.debug("ResponseString" + responseString);
                    } else {
                        responseString = s3WorkspaceService.getContent(bucketName, fileName, CHARSET_UTF8);
                        log.debug("ResponseString" + responseString);
                    }

                    /**
                     * The below code relies on the fact that Cancel/Decline are subsets of BookingRequestContract/PendingConfirmContract
                     * respectively. If this is no longer the case this should be reworked to catch
                     * parse exception thrown from Json.fromJsonString method and then serialize Cancel/Decline
                     */
                    List<ValidationError> errors;
                    switch (contextCode) {
                        case RAC:
                            errors = new ArrayList<>();
                            BookingRequestContract customerRequest = customDeserialize(BookingRequestContract.class, responseString, errors);

                            //throw error if State is missing
                            if(customerRequest.getBookingStateValue() == null) {
                                throw new InternalException("Booking State is Invalid/Missing " + responseString);
                            }

                            // exit for legacy bookings
                            if (!migrationLogic.isRACMigrated(customerRequest)) {
                                tokens.put(EventGenerator.TOKEN_IGNORED, "true");
                                continue;
                            }

                            switch (customerRequest.getBookingStateValue()) {
                                case REQUEST:
                                    //Throw error for struct validations
                                    if (isStructuralError) {
                                        throw new StructuralValidationException(responseString, annotations, customerRequest);
                                    }

                                    if (!errors.isEmpty()) {
                                        throw new BookingValidationException(responseString, errors, customerRequest, null);
                                    }
                                    applyService(customerRequest, PartyRole.Booker, bookingService::request, BookingState.REQUEST, metaData);
                                    break;
                                case AMEND:
                                    //Throw error for struct validations
                                    if (isStructuralError) {
                                        throw new StructuralValidationException(responseString, annotations, customerRequest);
                                    }

                                    if (!errors.isEmpty()) {
                                        throw new BookingValidationException(responseString, errors, customerRequest, null);
                                    }
                                    applyService(customerRequest, PartyRole.Booker, bookingService::amend, BookingState.AMEND, metaData);
                                    break;
                                case CANCEL:
                                    errors.clear();
                                    CancelMessage cancelMessage = customDeserialize(CancelMessage.class, responseString, errors);
                                    //Throw error for struct validations
                                    if (isStructuralError) {
                                        throw new StructuralValidationException(responseString, annotations, cancelMessage);
                                    }

                                    applyService(cancelMessage, PartyRole.Booker, bookingService::cancel, BookingState.CANCEL, metaData);
                                    break;
                                default:
                                    throw new InternalException("In context: " + contextCode +
                                            ", unrecognized message: " + responseString);
                            }
                            break;
                        case CPD:
                            errors = new ArrayList<>();
                            ConfirmPendingMessage carrierRequest = customDeserialize(ConfirmPendingMessage.class, responseString, errors);

                            if (!shouldProcess(carrierRequest)) {
                                tokens.put(EventGenerator.TOKEN_IGNORED, "true");
                        		continue;
                            }
                            
                            log.info("Received AWS booking response with InttraRef :" + carrierRequest.getInttraReference());
                            //throw error if State is missing
                            if(carrierRequest.getBookingState() == null) {
                                throw new InternalException("Booking State is Invalid/Missing " + responseString);
                            }
                                switch (carrierRequest.getBookingState()) {
                                    case CONFIRM:
                                        //Throw error for struct validations
                                        if (isStructuralError) {
                                            throw new StructuralValidationException(responseString, annotations, carrierRequest);
                                        }
                                        if (!errors.isEmpty()) {
                                            throw new BookingValidationException(responseString, errors, carrierRequest, null);
                                        }
                                        applyService(carrierRequest, PartyRole.Carrier, bookingService::confirm, BookingState.CONFIRM, metaData);
                                        break;
                                    case PENDING:
                                        //Throw error for struct validations
                                        if (isStructuralError) {
                                            throw new StructuralValidationException(responseString, annotations, carrierRequest);
                                        }
                                        if (!errors.isEmpty()) {
                                            throw new BookingValidationException(responseString, errors, carrierRequest, null);
                                        }
                                        applyService(carrierRequest, PartyRole.Carrier, bookingService::pending, BookingState.PENDING, metaData);
                                        break;
                                    case REPLACE:
                                        errors.clear();
                                        DeclineReplaceMessage replaceMessage = customDeserialize(DeclineReplaceMessage.class, responseString, errors);
                                        //Throw error for struct validations
                                        if (isStructuralError) {
                                            throw new StructuralValidationException(responseString, annotations, replaceMessage);
                                        }
                                        if (!errors.isEmpty()) {
                                            throw new BookingValidationException(responseString, errors, replaceMessage, null);
                                        }
                                        applyService(replaceMessage, PartyRole.Carrier, bookingService::replace, BookingState.REPLACE, metaData);
                                        break;
                                    case DECLINE:
                                        errors.clear();
                                        DeclineReplaceMessage declineMessage = customDeserialize(DeclineReplaceMessage.class, responseString, errors);
                                        //Throw error for struct validations
                                        if (isStructuralError) {
                                            throw new StructuralValidationException(responseString, annotations, declineMessage);
                                        }
                                        if (!errors.isEmpty()) {
                                            throw new BookingValidationException(responseString, errors, declineMessage, null);
                                        }
                                        applyService(declineMessage, PartyRole.Carrier, bookingService::decline, BookingState.DECLINE, metaData);
                                        break;
                                    default:
                                        throw new InternalException("In context: " + contextCode +
                                                ", unrecognized message: " + responseString);
                                }
                            break;
                        default:
                            throw new InternalException(("Unrecognized context code: " + responseString));
                    }
                } catch (StructuralValidationException e) {
                    log.error("Edi Validation Exception occurred in processing message: ", e);
                    outboundService.processBusinessErrors(e.getContract(), null, e.parseErrors(), metaData);
                } catch (AuthorizationException e) {
                    log.error("Authorization Exception occurred in processing message: ", e);
                    outboundService.processBusinessErrors(e.getContract(), e.getEnrichedAttributes(), codedToResponse(e), metaData);
                } catch (BookingNotFoundException e) {
                    log.error("Booking Not Found Exception occurred in processing message: ", e);
                    outboundService.processBusinessErrors(e.getContract(), e.getEnrichedAttributes(), codedToResponse(e), metaData);
                } catch (ResolutionException e) {
                    log.error("Authorization Exception occurred in processing message: ", e);
                    outboundService.processBusinessErrors(e.getContract(), e.getEnrichedAttributes(), codedToResponse(e), metaData);
                } catch (BookingValidationException e) {
                    log.error("Validation Exception occurred in processing message: ", e);
                    outboundService.processBusinessErrors(e.getContract(), e.getEnrichedAttributes(),
                            validationErrorsToResponse(e.getErrors()), metaData);
                } catch (StateTransitionException e) {
                    log.error(e.getMessage());
                    outboundService.processBusinessErrors(e.getContract(), e.getEnrichedAttributes(), codedToResponse(e), metaData);
                } catch (InternalException e) {
                    log.error(e.getMessage());
                    success = false;
                    outboundService.processInternalError(e.getContract(), e, metaData);
                } catch (Exception e) {
                    log.error("Unexpected exception occurred", e);
                    success = false;
                    InternalException internalException = new InternalException("Unexpected exception occurred.", e);
                    outboundService.processInternalError(null, internalException, metaData);
                } finally {
                    eventLogger.logCloseRunEvent(inbound, metaData, success, tokens);
                    // Errors count as processed, no reason to retry message.
                    successCallback.accept(message);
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

        Party party = partyLocator.resolveParty(message.getParty(role), INTTRA_ID);
        if (party == null || StringUtils.isBlank(party.getPartyId())) {
            log.error("No submitter found.");
            throw new RuntimeException("No submitter found.");
        }
        principal.setCompanyId(Integer.parseInt(party.getPartyId()));
        principal.setCompanyName(party.getPartyName());
        return principal;
    }
    
    private <T extends Contract> void applyService(T message, PartyRole role,
                                                   BookingServiceFunction<T> service, BookingState validState, MetaData metaData) {
    	Client principal = calcPrincipal(partyLocator, role, message);
        final BookingResult result = service.accept(principal, message, Channel.EDI, metaData);
    }

    protected <T> T convertFromJson(String json, Class<T> type) {
        return Json.fromJsonString(json, type);
    }

    @FunctionalInterface
    public interface BookingServiceFunction<T extends Contract> {
        BookingResult accept(InttraPrincipal t, T u, Channel v, MetaData m);
    }

    public static <T extends CodedException> MultivaluedHashMap<String, String> codedToResponse(CodedException coded) {
        MultivaluedHashMap<String, String> errors = new MultivaluedHashMap<>(1);

        errors.putSingle(coded.getCode(), coded.getMessage());
        return errors;
    }

    public static MultivaluedHashMap<String, String> validationErrorsToResponse(List<ValidationError> validationErrors) {
        MultivaluedHashMap<String, String> errors = new MultivaluedHashMap<>();
        for (ValidationError error: validationErrors) {
            errors.add(error.getCode(), error.getMessage());
        }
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
                if (beanDescription.getBeanClass() == Integer.class
                        || beanDescription.getBeanClass() == Double.class
                        || beanDescription.getBeanClass() == Long.class) {
                    return new NumberDeserializer(beanDescription.getBeanClass(), errors);
                }
                return deserializer;
            }
        });
        mapper.registerModule(simpleModule);
        JsonParser parser = factory.createParser(receivedMessage);
        return mapper.readValue(parser, contractType);
    }


}

