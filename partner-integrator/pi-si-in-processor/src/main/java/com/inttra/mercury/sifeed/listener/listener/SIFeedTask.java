/*
 * @author rvk002
 */
package com.inttra.mercury.sifeed.listener.listener;

import com.google.inject.Inject;
import com.ibm.mq.MQMessage;
import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.handler.IFeedHandler;
import com.inttra.mercury.common.listener.CPartnerIntegratorListener;
import com.inttra.mercury.common.listener.mq.MQService;
import com.inttra.mercury.common.util.CMessageContext;
import com.inttra.mercury.sifeed.config.SIApplicationConfig;
import com.inttra.mercury.sifeed.impl.SIFeedHandler;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SIFeedTask extends CPartnerIntegratorListener {

    private SIFeedHandler siFeedHandler;
    private MQService mqService;
    private SIApplicationConfig config;

    @Inject
    public SIFeedTask(SIFeedHandler siFeedHandler
            , MQService mqService
            , SIApplicationConfig config) {
        this.siFeedHandler = siFeedHandler;
        this.mqService = mqService;
        this.config = config;
    }

    protected CMessageContext process(String message, CMessageContext msgcontext) throws EException {
        IFeedHandler handler = siFeedHandler;
        handler.process(msgcontext);
        return msgcontext;
    }
}
