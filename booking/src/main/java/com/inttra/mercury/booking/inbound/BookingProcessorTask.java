package com.inttra.mercury.booking.inbound;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.common.listener.model.MetaData;
import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.service.BookingDisposition;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.booking.service.PartyLocator;
import com.inttra.mercury.booking.util.Json;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.UncheckedIOException;
import java.util.List;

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

    private S3WorkspaceService s3WorkspaceService;
    private BookingService bookingService;
    private PartyLocator partyLocator;

    @Inject
    public BookingProcessorTask(S3WorkspaceService s3WorkspaceService, BookingService bookingService,
                                PartyLocator partyLocator) {
        this.s3WorkspaceService = s3WorkspaceService;
        this.bookingService = bookingService;
        this.partyLocator = partyLocator;
    }

    public boolean process(List<Message> messages) {
        log.debug("Processing Messages: " );
        if (messages != null && !messages.isEmpty()) {
            for (Message message : messages) {
                try {
                    MetaData metaData = convertFromJson(message.getBody(), MetaData.class);
                    String bucketName = metaData.getBucket();
                    String fileName = metaData.getFileName();
                    String responseString = s3WorkspaceService.getContent(bucketName, fileName);

                    log.debug("ResponseString" + responseString);

                    log.debug("Metadata: " + Json.toJsonString(metaData));
                    String contextCode = metaData.getProjections().get(MetaData.Projection.CONTEXT_CODE);
                    log.debug("ContextCode: " + contextCode);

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
                                DeclineMessage carrierDecline = convertToDeclineMessage(responseString);
                                if (carrierRequest != null) {
                                    applyService(carrierDecline, PartyRole.Carrier, bookingService::decline, BookingState.DECLINE);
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
            Party party = partyLocator.resolveParty(message.getParty(role), INTTRA_ID);
            if (party == null || StringUtils.isBlank(party.getPartyId()) ) {
                log.error("Party not found");
                throw new Exception("Party not found");
            }
            principal.setCompanyId(Integer.parseInt(party.getPartyId()));
            final BookingResult result = service.accept(principal, message, Channel.EDI);
            if (result.getDisposition() == BookingDisposition.REJECTED) {
                throw new RuntimeException() {
                    private BookingResult result;
                };
            }
        }
    }

    protected <T> T convertFromJson(String json, Class<T> type) {
    	return Json.fromJsonString(json, type);
    }

    @FunctionalInterface
    public interface BookingServiceFunction<T extends Contract> {
        BookingResult accept(InttraPrincipal t, T u, Channel v) throws Exception;
    }

    private DeclineMessage convertToDeclineMessage(String responseString)
    {
        ConfirmPendingMessage confirmPendingMessage = convertFromJson(responseString, ConfirmPendingMessage.class);
        DeclineMessage declineMessage = new DeclineMessage();

        declineMessage.setBookingState(confirmPendingMessage.getBookingState());
        declineMessage.setSenderID(confirmPendingMessage.getSenderID());
        declineMessage.setPayloadID(confirmPendingMessage.getPayloadID());
        declineMessage.setMessageDate(confirmPendingMessage.getMessageDate());
        declineMessage.setCreationDate(confirmPendingMessage.getCreationDate());
        declineMessage.setInttraReference(confirmPendingMessage.getInttraReference());
        declineMessage.setTransactionContact(confirmPendingMessage.getTransactionContact());
        declineMessage.setCarrierReferenceNumber(confirmPendingMessage.getCarrierReferenceNumber());
        declineMessage.setCarrierComments(confirmPendingMessage.getGeneralComments());
        declineMessage.setParties(confirmPendingMessage.getParties());
        return  declineMessage;
    }

}
