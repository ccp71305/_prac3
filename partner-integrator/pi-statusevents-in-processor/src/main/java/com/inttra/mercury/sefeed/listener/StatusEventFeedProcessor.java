/*
 * @author rvk002
 */
package com.inttra.mercury.sefeed.listener;

import com.google.inject.Inject;
import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.handler.IFeedHandler;
import com.inttra.mercury.common.listener.CPartnerIntegratorListener;
import com.inttra.mercury.common.util.CMessageContext;
import com.inttra.mercury.sefeed.handler.impl.SEFeedHandler;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class StatusEventFeedProcessor extends CPartnerIntegratorListener {

    private SEFeedHandler seFeedHandler;

    @Inject
    public StatusEventFeedProcessor(SEFeedHandler seFeedHandler) {
        this.seFeedHandler = seFeedHandler;
    }

    protected CMessageContext process(String message, CMessageContext msgcontext) throws EException {
        IFeedHandler handler = seFeedHandler;
        handler.process(msgcontext);
        return msgcontext;
    }
}
