/*
 * @author rvk002
 */
package com.inttra.mercury.bkfeed.listener;

import com.google.inject.Inject;
import com.inttra.mercury.bkfeed.handler.impl.BookingFeedHandler;
import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.handler.IFeedHandler;
import com.inttra.mercury.common.listener.CPartnerIntegratorListener;
import com.inttra.mercury.common.util.CMessageContext;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class BookingFeedTask extends CPartnerIntegratorListener {

    private BookingFeedHandler bookingFeedHandler;

    @Inject
    public BookingFeedTask(BookingFeedHandler bookingFeedHandler) {
        this.bookingFeedHandler = bookingFeedHandler;
    }

    protected CMessageContext process(String message, CMessageContext msgcontext) throws EException {
		log.info("Message ->" + message);
        IFeedHandler handler = bookingFeedHandler;
        handler.process(msgcontext);
        return msgcontext;
    }
}
