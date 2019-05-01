package com.inttra.mercury.bkfeed.service;

import com.google.inject.Inject;
import com.inttra.mercury.bkfeed.transform.CancelContractTransformer;
import com.inttra.mercury.bkfeed.transform.ConfirmPendingContractTransformer;
import com.inttra.mercury.bkfeed.transform.DeclineReplaceContractTransformer;
import com.inttra.mercury.bkfeed.transform.RequestAmendContractTransformer;
import com.inttra.mercury.bkfeed.transform.Utils;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class BookingService {

    private RequestAmendContractTransformer requestAmendContractTransformer;
    private CancelContractTransformer cancelContractTransformer;
    private ConfirmPendingContractTransformer confirmPendingContractTransformer;
    private DeclineReplaceContractTransformer declineReplaceContractTransformer;
    private BookingPersistanceService bookingPersistanceService;

    @Inject
    public BookingService(RequestAmendContractTransformer requestAmendContractTransformer,
                          CancelContractTransformer cancelContractTransformer,
                          ConfirmPendingContractTransformer confirmPendingContractTransformer,
                          DeclineReplaceContractTransformer declineReplaceContractTransformer,
                          BookingPersistanceService bookingPersistanceService) {
        this.requestAmendContractTransformer = requestAmendContractTransformer;
        this.cancelContractTransformer = cancelContractTransformer;
        this.confirmPendingContractTransformer = confirmPendingContractTransformer;
        this.declineReplaceContractTransformer = declineReplaceContractTransformer;
        this.bookingPersistanceService = bookingPersistanceService;
    }

    public void processBookingMessage(CBookingVO bookingVO) throws Exception {
        log.info("Booking transformation Started...");
        BookingDetail bookingDetail = getBookingDetail(bookingVO);
        log.info("Booking transformation ended...");
        bookingPersistanceService.save(bookingDetail);
        log.info("Booking persisted with bookingId: " + bookingDetail.getBookingId());

    }

    private BookingDetail getBookingDetail(CBookingVO bookingVO) throws Exception {
        BookingState bookingState = Utils.getBookingState(bookingVO);
        switch (bookingState) {
            case REQUEST:
            case AMEND:
                return requestAmendContractTransformer.getBookingMessage(bookingVO);

            case CANCEL:
                return cancelContractTransformer.getBookingMessage(bookingVO);

            case CONFIRM:
            case PENDING:
                return confirmPendingContractTransformer.getBookingMessage(bookingVO);

            case DECLINE:
            case REPLACE:
                return declineReplaceContractTransformer.getBookingMessage(bookingVO);

            default:
                throw new Exception("Invalid booking state");
        }
    }
}
