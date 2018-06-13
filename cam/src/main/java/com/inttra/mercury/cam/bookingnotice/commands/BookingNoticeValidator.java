package com.inttra.mercury.cam.bookingnotice.commands;

import com.google.common.collect.ImmutableList;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.BookingEventsAttacher;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeView;
import com.inttra.mercury.cam.bookingnotice.model.Carrier;
import com.inttra.mercury.cam.bookingnotice.model.FirstMainCarriage;
import com.inttra.mercury.cam.bookingnotice.model.LastMainCarriage;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeService;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.service.message.ErrorMessagesService;
import com.inttra.mercury.cam.core.service.message.ErrorString;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.forecast.validator.ConnectionType;
import com.inttra.mercury.cam.redshift.model.BookingState;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.apache.commons.lang3.StringUtils.isNotBlank;

@Singleton
public class BookingNoticeValidator extends AbstractBookingCommandHandler<BookingCommand.Validate> {
    private final BookingNoticeService bookingNoticeService;
    private final ViewRecovery viewRecovery;
    private final NetworkParticipantServiceClient networkParticipantClient;
    private final GeographyClient geographyClient;
    private final ErrorMessagesService errorMessagesService;

    public interface BookingErrorMessages {
        String CARRIER_NOTCONNECTED = "cfast.error.bookingnotice.carrier.notconnected";
        String CARRIER_NOTFOUND = "cfast.error.bookingnotice.carrier.notfound";
        String CARRIER_BLANK = "cfast.error.bookingnotice.carrier.blank";
        String PORTOFLOAD_INVALID = "cfast.error.bookingnotice.portofload.invalid";
        String FIRSTCARRIAGE_BLANK = "cfast.error.bookingnotice.firstcarriage.blank";
        String PORTOFDISCHARGE_INVALID = "cfast.error.bookingnotice.portofdischarge.invalid";
        String LASTCARRIAGE_BLANK = "cfast.error.bookingnotice.lastcarriage.blank";
        String INVALID_STATE = "cfast.error.bookingnotice.state.invalid";
        String FFREF_REQUEST_DUPLICATE = "cfast.error.bookingnotice.ffref.duplicate";
        String FFREF_REQUEST_BLANK = "cfast.error.bookingnotice.ffref.blank";
    }

    @Inject
    public BookingNoticeValidator(BookingNoticeService bookingNoticeService, ViewRecovery viewRecovery, BookingEventsAttacher bookingEventsAttacher,
                                  GeographyClient geographyClient, NetworkParticipantServiceClient networkParticipantClient, ErrorMessagesService errorMessagesService) {
        super(bookingNoticeService, viewRecovery, bookingEventsAttacher);
        this.viewRecovery = viewRecovery;
        this.networkParticipantClient = networkParticipantClient;
        this.geographyClient = geographyClient;
        this.errorMessagesService = errorMessagesService;
        this.bookingNoticeService = bookingNoticeService;
    }

    @Override
    protected List<BookingEvent> handleCommand(BookingNotice bookingNotice, BookingNoticeView bookingNoticeView, BookingCommand.Validate command) {
        if (!BookingState.isCodeValid(bookingNotice.getState())) {
            String errorMessage = errorMessagesService.formatError(command.getTenantContext(), ErrorString.wrap(BookingErrorMessages.INVALID_STATE));
            BookingEvent.Rejected rejected = BookingEvent.Rejected.builder()
                    .tenantContext(command.getTenantContext())
                    .parentBookingRequestId(bookingNotice.getUniqueId())
                    .sourceBookingNoticeId(bookingNotice.getUniqueId())
                    .freightForwarderReference(bookingNotice.getFreightForwarderReference())
                    .reasons(ImmutableList.of(errorMessage))
                    .build();
            return Collections.singletonList(rejected);
        }
        if (BookingState.isRequest(bookingNotice) && BookingState.isExternalSource(bookingNotice)) {
            return validateRequest(command.getTenantContext(), bookingNotice);
        }
        return Collections.emptyList();
    }

    private List<BookingEvent> validateRequest(TenantContext tenantContext, BookingNotice bookingNoticeRequest) {
        List<ErrorString> errors = new ArrayList<>();
        final String freightForwarderReference = bookingNoticeRequest.getFreightForwarderReference();

        validateFfRef(tenantContext, bookingNoticeRequest, errors);
        validateCarrier(tenantContext, errors, bookingNoticeRequest.getCarrier());
        validateFirstMainCarriage(errors, bookingNoticeRequest.getFirstMainCarriage());
        validateLastMainCarriage(errors, bookingNoticeRequest.getLastMainCarriage());

        if (!errors.isEmpty()) {
            List<String> reasons = errors.stream()
                    .map(errorString -> errorMessagesService.formatError(tenantContext, errorString))
                    .collect(Collectors.toList());
            BookingEvent.Rejected rejected = BookingEvent.Rejected.builder()
                    .tenantContext(tenantContext)
                    .parentBookingRequestId(bookingNoticeRequest.getUniqueId())
                    .sourceBookingNoticeId(bookingNoticeRequest.getUniqueId())
                    .freightForwarderReference(freightForwarderReference)
                    .reasons(reasons)
                    .build();
            return Collections.singletonList(rejected);
        }
        return Collections.emptyList();
    }

    private void validateFfRef(TenantContext tenantContext, BookingNotice bookingNoticeRequest, List<ErrorString> errors) {
        String freightForwarderReference = bookingNoticeRequest.getFreightForwarderReference();
        if (isNotBlank(freightForwarderReference)) {
            Optional<BookingNotice> requestByFreightForwarderRef = bookingNoticeService.findByFreightForwarderRef(tenantContext, freightForwarderReference)
                    .stream()
                    .filter(bookingNotice -> !bookingNotice.getUniqueId().equals(bookingNoticeRequest.getUniqueId()))
                    .filter(BookingState::isRequest)
                    .filter(BookingState::isExternalSource)
                    .findFirst();
            if (requestByFreightForwarderRef.isPresent()) {
                BookingNotice bookingNoticeDuplicate = requestByFreightForwarderRef.get();
                BookingNoticeView duplicateView = viewRecovery.recover(bookingNoticeDuplicate);
                if (duplicateView.isValid()) {
                    errors.add(ErrorString.wrap(BookingErrorMessages.FFREF_REQUEST_DUPLICATE, bookingNoticeDuplicate.getUniqueId()));
                }
            }
        } else {
            errors.add(ErrorString.wrap(BookingErrorMessages.FFREF_REQUEST_BLANK));
        }
    }

    private void validateCarrier(TenantContext tenantContext, List<ErrorString> errors, Carrier carrier) {
        if (carrier != null && isNotBlank(carrier.getScac())) {
            String scacCode = carrier.getScac().trim();
            Optional<NetworkParticipant> networkParticipantByScac = networkParticipantClient.findNetworkParticipantByScac(scacCode);
            if (networkParticipantByScac.isPresent()) {
                NetworkParticipant carrierParticipant = networkParticipantByScac.get();
                Map<Integer, Boolean> connectionBetweenParticipants = networkParticipantClient.verifyConnectionBetweenParticipants(tenantContext.getGlobalParticipantId(),
                        ConnectionType.CARRIER.getType(), ImmutableList.of(carrierParticipant.getId()));
                if (!connectionBetweenParticipants.getOrDefault(carrierParticipant.getId(), false)) {
                    ErrorString carrierNotConnected = ErrorString.wrap(BookingErrorMessages.CARRIER_NOTCONNECTED, scacCode);
                    errors.add(carrierNotConnected);
                }
            } else {
                ErrorString carrierNotFound = ErrorString.wrap(BookingErrorMessages.CARRIER_NOTFOUND, scacCode);
                errors.add(carrierNotFound);
            }
        } else {
            ErrorString noCarrierInfo = ErrorString.wrap(BookingErrorMessages.CARRIER_BLANK);
            errors.add(noCarrierInfo);
        }
    }

    private void validateFirstMainCarriage(List<ErrorString> errors, FirstMainCarriage firstMainCarriage) {
        if (firstMainCarriage != null && isNotBlank(firstMainCarriage.getPortOfLoadUNLoc())) {
            String portOfLoadUNLoc = firstMainCarriage.getPortOfLoadUNLoc();
            if (!geographyClient.getByUnlocCode(portOfLoadUNLoc).isPresent()) {
                ErrorString invalidPort = ErrorString.wrap(BookingErrorMessages.PORTOFLOAD_INVALID, portOfLoadUNLoc);
                errors.add(invalidPort);
            }
        } else {
            ErrorString invalidFirstMainCarriage = ErrorString.wrap(BookingErrorMessages.FIRSTCARRIAGE_BLANK);
            errors.add(invalidFirstMainCarriage);
        }
    }

    private void validateLastMainCarriage(List<ErrorString> errors, LastMainCarriage lastMainCarriage) {
        if (lastMainCarriage != null && isNotBlank(lastMainCarriage.getPortOfDischargeUNLoc())) {
            String portOfDischargeUNLoc = lastMainCarriage.getPortOfDischargeUNLoc();
            if (!geographyClient.getByUnlocCode(portOfDischargeUNLoc).isPresent()) {
                ErrorString invalidPort = ErrorString.wrap(BookingErrorMessages.PORTOFDISCHARGE_INVALID, portOfDischargeUNLoc);
                errors.add(invalidPort);
            }
        } else {
            ErrorString invalidLastMainCarriage = ErrorString.wrap(BookingErrorMessages.LASTCARRIAGE_BLANK);
            errors.add(invalidLastMainCarriage);
        }
    }
}
