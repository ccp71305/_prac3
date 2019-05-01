package com.inttra.mercury.bkfeed.transform;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.booking.model.BookingDetail;

public interface ContractTransformer {

    BookingDetail getBookingMessage(CBookingVO bookingVO) throws Exception;
}
