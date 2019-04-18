package com.inttra.mercury.bkfeed.transform;

import com.inttra.mercury.bkfeed.vo.CBookingVO;

public class BookingTransformer {

    private CBookingVO bookingVO;

    public BookingTransformer(CBookingVO bookingVO) {
        this.bookingVO = bookingVO;
    }

    public ContractTransformer getContractTransformer() throws Exception {
        return getTransformer(bookingVO);
    }


    private ContractTransformer getTransformer(CBookingVO bookingVO) throws Exception {
        switch (bookingVO.getProceesorType()) {
            case BOOKING_CUSTOMER:
                return new CustomerContractTransformer(bookingVO.getPartnerObj());

            case BOOKING_CARRIER:
                return new CarrierContractTransformer(bookingVO.getPartnerObj());

                default:
                    throw new Exception("Invalid DataFeedType for Booking feed");

        }
    }

}
