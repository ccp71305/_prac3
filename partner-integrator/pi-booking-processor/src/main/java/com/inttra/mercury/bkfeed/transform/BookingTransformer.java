package com.inttra.mercury.bkfeed.transform;

import com.google.inject.Inject;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.booking.model.BookingState;

public class BookingTransformer {

    private EnrichmentService enrichmentService;
    @Inject
    public BookingTransformer(EnrichmentService enrichmentService) {
        this.enrichmentService = enrichmentService;
    }

    public ContractTransformer getContractTransformer(CBookingVO bookingVO) throws Exception {
        return getTransformer(bookingVO);
    }


    private ContractTransformer getTransformer(CBookingVO bookingVO) throws Exception {
        BookingState bookingState = Utils.getBookingState(bookingVO);
        switch (bookingState) {
            case REQUEST:
            case AMEND:
                return new RequestAmendContractTransformer(bookingVO, enrichmentService);

            case CANCEL:
                return new CancelContractTransformer(bookingVO, enrichmentService);

            case CONFIRM:
            case PENDING:
                return new ConfirmPendingContractTransformer(bookingVO, enrichmentService);

            case DECLINE:
            case REPLACE:
                return new DeclineReplaceContractTransformer(bookingVO, enrichmentService);

                default:
                    throw new Exception("Invalid booking state");
        }
    }


}
