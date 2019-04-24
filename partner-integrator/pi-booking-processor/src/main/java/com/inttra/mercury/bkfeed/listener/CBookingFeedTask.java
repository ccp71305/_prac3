/*
 * @author rvk002
 */
package com.inttra.mercury.bkfeed.listener;

import com.google.inject.Inject;
import com.inttra.mercury.bkfeed.handler.impl.CBookingFeedHandler;
import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.handler.IFeedHandler;
import com.inttra.mercury.common.listener.CPartnerIntegratorListener;
import com.inttra.mercury.common.util.CMessageContext;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CBookingFeedTask extends CPartnerIntegratorListener {

    private CBookingFeedHandler bookingFeedHandler;

    @Inject
    public CBookingFeedTask(CBookingFeedHandler bookingFeedHandler) {
        this.bookingFeedHandler = bookingFeedHandler;
    }

    protected CMessageContext process(CMessageContext msgcontext) throws EException {
        log.debug("[Method Entry][process]");
        IFeedHandler handler = bookingFeedHandler;
        handler.process(msgcontext);
        log.debug("[Method Exit][process]");
        return msgcontext;
    }
}
