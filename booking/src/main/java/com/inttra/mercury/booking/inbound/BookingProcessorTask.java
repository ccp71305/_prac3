package com.inttra.mercury.booking.inbound;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.common.listener.model.MetaData;
import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import com.inttra.mercury.booking.common.listener.model.MetaData;
import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingConfirmationStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.booking.service.PartyLocator;
import com.inttra.mercury.booking.util.Json;
import com.sun.org.apache.xml.internal.dtm.ref.dom2dtm.DOM2DTM;
import lombok.extern.slf4j.Slf4j;

import java.io.UncheckedIOException;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * Processes the message, gets the file from S3 and maps it to Canonical Schedule Object POJO
 */
@Singleton
@Slf4j
public class BookingProcessorTask {


    private static final String RAC = "BK_REQUEST";
    private static final String CPD = "BK_CONFIRM";
    private static final String EDI_CLIENT = "BOOKING_ADMIN";
    private static final String INTTRA_ID = "1000";

    protected final static ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private final S3WorkspaceService s3WorkspaceService;
    private final BookingService bookingService;
    private final PartyLocator partyLocator;

    @Inject
    public BookingProcessorTask(S3WorkspaceService s3WorkspaceService, BookingService bookingService, PartyLocator partyLocator) {
        this.s3WorkspaceService = s3WorkspaceService;
        this.bookingService = bookingService;
        this.partyLocator = partyLocator;
    }

    public boolean process(List<Message> messages) {
        log.debug("Processing Messages");
        if (!messages.isEmpty()) {
            for (Message message : messages) {
                try {
                    MetaData metaData = OBJECT_MAPPER.readValue(message.getBody(), MetaData.class);
                    String bucketName = metaData.getBucket();
                    String fileName = metaData.getFileName();
                    String responseString = s3WorkspaceService.getContent(bucketName, fileName);

                    String contextCode = metaData.getProjections().get(MetaData.Projection.CONTEXT_CODE);

                    switch(contextCode) {
                        case RAC:
                            BookingRequestContract customerRequest = convertFromJson(responseString, BookingRequestContract.class);
                            if (customerRequest != null) {
                                applyService(customerRequest, PartyRole.Booker, bookingService::request, BookingState.REQUEST);
                                applyService(customerRequest, PartyRole.Booker, bookingService::amend, BookingState.AMEND);
                            } else {
                                CancelMessage cancelMessage = convertFromJson(responseString, CancelMessage.class);
                                if (cancelMessage != null) {
                                    applyService(cancelMessage, PartyRole.Booker, bookingService::cancel, BookingState.CANCEL);
                                } else {
                                    log.error(("Unrecognized message: " + responseString));
                                    //TODO auditing and internal error processing.
                                }
                            }
                            break;
                        case CPD:
                            ConfirmPendingMessage carrierRequest = convertFromJson(responseString, ConfirmPendingMessage.class);
                            if (carrierRequest != null) {
                                applyService(carrierRequest, PartyRole.Carrier, bookingService::confirm, BookingState.CONFIRM);
                                applyService(carrierRequest, PartyRole.Carrier, bookingService::pending, BookingState.PENDING);
                            } else {
                                DeclineMessage carrierDecline = convertFromJson(responseString, DeclineMessage.class);
                                if (carrierRequest != null) {
                                    applyService(carrierDecline, PartyRole.Carrier, bookingService::decline, BookingState.PENDING);
                                } else {
                                    log.error(("Unrecognized message: " + responseString));
                                    //TODO auditing and internal error processing.
                                }
                            }
                        default:
                            //TODO auditing and internal error processing.
                    }
                } catch (Exception e) {
                    log.error("Exception occurred in processing messages: ", e);
                }
            }
        }
        return true;
    }


    private <T extends Contract> void applyService(T message, PartyRole role,
                                                      BookingServiceFunction<T> service, BookingState validState) throws Exception {
        InttraPrincipal principal = Client.builder().clientId(EDI_CLIENT).build();

        if (message.getBookingStateValue() == validState) {
            Party party = resolveParty(message, role, INTTRA_ID);
            principal.setCompanyId(Integer.parseInt(party.getPartyId()));
            service.accept(principal, message, Channel.EDI);
        }
    }

    private Party resolveParty(Contract message, PartyRole role, String ownerId) {
        Party party = partyLocator.resolveParty(message.getParty(role), INTTRA_ID);
        if (party == null) {
            log.error("Booker not found");
            //TODO auditing and internal error processing
        }
        return party;
    }

    private <T> T convertFromJson(String json, Class<T> type) {
        try {
            return Json.fromJsonString(json, type);
        } catch (UncheckedIOException io) {
        }
        return null;
    }

    @FunctionalInterface
    public interface BookingServiceFunction<T extends Contract> {
        BookingResult accept(InttraPrincipal t, T u, Channel v) throws Exception;
    }

}
