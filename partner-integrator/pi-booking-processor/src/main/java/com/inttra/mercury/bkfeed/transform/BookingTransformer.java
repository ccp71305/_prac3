package com.inttra.mercury.bkfeed.transform;

import com.google.inject.Inject;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.booking.model.BookingState;

public class BookingTransformer {

    @Inject
    public BookingTransformer() {

    }

    public ContractTransformer getContractTransformer(CBookingVO bookingVO) throws Exception {
        return getTransformer(bookingVO);
    }


    private ContractTransformer getTransformer(CBookingVO bookingVO) throws Exception {
        BookingState bookingState = Utils.getBookingState(bookingVO);
        switch (bookingState) {
            case REQUEST:
            case AMEND:
                return new RequestAmendContractTransformer(bookingVO.getPartnerObj());

            case CANCEL:
                return new CancelContractTransformer(bookingVO.getPartnerObj());

            case CONFIRM:
            case PENDING:
            case REPLACE:
                return new ConfirmPendingContractTransformer(bookingVO.getPartnerObj());

            case DECLINE:
                return new DeclineContractTransformer(bookingVO.getPartnerObj());

                default:
                    throw new Exception("Invalid booking state");
        }
    }


}
