package com.inttra.mercury.cam.bookingnotice.service;

import com.google.common.collect.ImmutableList;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeError;
import com.inttra.mercury.cam.bookingnotice.model.Carrier;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.redshift.model.BookingState;

import java.util.ArrayList;
import java.util.List;

@Singleton
public class BookingNoticeValidator {
    private static final ImmutableList<String> VALID_STATE_VALUES1 =
            ImmutableList.of("Request", "Amend", "Cancel", "Confirm", "Decline");
    private NetworkParticipantServiceClient networkParticipantClient;
    private GeographyClient geographyClient;

    @Inject
    public BookingNoticeValidator(GeographyClient geographyClient, NetworkParticipantServiceClient networkParticipantClient) {
        this.networkParticipantClient = networkParticipantClient;
        this.geographyClient = geographyClient;
    }

    public List<BookingNoticeError> validate(List<BookingNotice> bookingNotices) {
        int index = 1;
        List<BookingNoticeError> bookingNoticeErrors = new ArrayList<>();
        for (BookingNotice bookingNotice : bookingNotices) {
            bookingNoticeErrors.addAll(validate(bookingNotice, index++));
        }
        return bookingNoticeErrors;
    }

    protected List<BookingNoticeError> validate(BookingNotice data, int index) {
        final List<BookingNoticeError> errors = new ArrayList<>();
        validateStateAndAddErrors(data.getState(), index, errors);
        validateCarrierAndAddErrors(data.getCarrier(), index, errors);
        validatePortOfLoadUNLocAndAddErrors(data, index, errors);
        validatePortOfDischargeUNLocAndAddErrors(data, index, errors);
        return errors;
    }

    private void addError(int index, String code, List<BookingNoticeError> errors) {
        BookingNoticeError BookingNoticeError = new BookingNoticeError();
        BookingNoticeError.setCode(code);
        BookingNoticeError.setIndex(index);
        errors.add(BookingNoticeError);
    }

    private boolean isBookingStateValidate(String state) {
        return BookingState.isCodeValid(state);
    }

    private boolean isCarrierScacNullorEmpty(Carrier carrier) {
        return carrier == null || carrier.getScac() == null;
    }

    private boolean isCarrierScacValid(Carrier carrier) {
        if (isCarrierScacNullorEmpty(carrier) ||
                networkParticipantClient.findNetworkParticipantByScac(carrier.getScac()).isPresent()) {
            return true;
        }
        return false;
    }

    private boolean isPortOfLoadUNLocValid(BookingNotice data) {
        boolean result = true;
        if (data.getFirstMainCarriage() != null && data.getFirstMainCarriage().getPortOfLoadUNLoc() != null) {
            if (!geographyClient.getByUnlocCode(data.getFirstMainCarriage().getPortOfLoadUNLoc()).isPresent()) {
                result = false;
            }
        }
        return result;
    }

    private boolean isPortOfDischargeUNLocValid(BookingNotice data) {
        boolean result = true;
        if (data.getLastMainCarriage() != null && data.getLastMainCarriage().getPortOfDischargeUNLoc() != null) {
            if (!geographyClient.getByUnlocCode(data.getLastMainCarriage().getPortOfDischargeUNLoc()).isPresent()) {
                result = false;
            }
        }
        return result;
    }

    protected void validateStateAndAddErrors(String state, int index, List<BookingNoticeError> errors) {
        if (!isBookingStateValidate(state)) {
            addError(index, "InvalidState", errors);
        }
    }

    protected void validateCarrierAndAddErrors(Carrier carrier, int index, List<BookingNoticeError> errors) {
        if (!isCarrierScacValid(carrier)) {
            addError(index, "InvalidCarrierSCAC", errors);
        }
    }

    protected void validatePortOfLoadUNLocAndAddErrors(BookingNotice data, int index, List<BookingNoticeError> errors) {
        if (!isPortOfLoadUNLocValid(data)) {
            addError(index, "InvalidPortOfLoad", errors);
        }
    }

    protected void validatePortOfDischargeUNLocAndAddErrors(BookingNotice data, int index, List<BookingNoticeError> errors) {
        if (!isPortOfDischargeUNLocValid(data)) {
            addError(index, "InvalidPortOfDischarge", errors);
        }
    }

}
