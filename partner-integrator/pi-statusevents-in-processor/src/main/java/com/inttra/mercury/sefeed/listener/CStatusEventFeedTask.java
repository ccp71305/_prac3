/*
 * @author rvk002
 */
package com.inttra.mercury.sefeed.listener;

import com.google.inject.Inject;
import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.handler.IFeedHandler;
import com.inttra.mercury.common.listener.CPartnerIntegratorListener;
import com.inttra.mercury.common.util.CMessageContext;
import com.inttra.mercury.sefeed.handler.impl.CSEFeedHandler;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CStatusEventFeedTask extends CPartnerIntegratorListener {

    private CSEFeedHandler seFeedHandler;

    @Inject
    public CStatusEventFeedTask(CSEFeedHandler seFeedHandler) {
        this.seFeedHandler = seFeedHandler;
    }

    protected CMessageContext process(String message, CMessageContext msgcontext) throws EException {
        log.debug("[Method Entry][process]");
        IFeedHandler handler = seFeedHandler;
        handler.process(msgcontext);
        log.debug("[Method Exit][process]");
        return msgcontext;
    }
}
