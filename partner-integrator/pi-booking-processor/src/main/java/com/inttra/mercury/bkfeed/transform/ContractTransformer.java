package com.inttra.mercury.bkfeed.transform;

import com.inttra.mercury.booking.model.BookingDetail;

public interface ContractTransformer {

    BookingDetail getBookingMessage() throws Exception;
}
