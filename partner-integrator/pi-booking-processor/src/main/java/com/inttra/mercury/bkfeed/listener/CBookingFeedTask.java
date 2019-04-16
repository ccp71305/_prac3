/*
 * @author rvk002
 */
package com.inttra.mercury.bkfeed.listener;

import com.inttra.mercury.bkfeed.handler.impl.CBookingFeedHandler;
import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.handler.IFeedHandler;
import com.inttra.mercury.common.ilog.CILogContext;
import com.inttra.mercury.common.listener.CPartnerIntegratorListener;
import com.inttra.mercury.common.util.CMessageContext;
import lombok.extern.slf4j.Slf4j;

/**
 * The Class CListenerBean.
 *
 * @author rvk002
 */
@Slf4j
public class CBookingFeedTask extends CPartnerIntegratorListener {

    CBookingFeedHandler bookingFeedHandler;

    public CBookingFeedTask(CBookingFeedHandler bookingFeedHandler) {
        this.bookingFeedHandler = bookingFeedHandler;
    }

    /**
     * Process the Text message received.
     *
     * @param msgcontext the msgcontext
     * @param icx        the icx
     * @return the c message context
     * @throws EException the e exception
     */
    protected CMessageContext process(CMessageContext msgcontext, CILogContext icx) throws EException {

        log.debug("[Method Entry][process]");

        String dataFeedType;

        dataFeedType = msgcontext.getDataFeedType().toString();

        IFeedHandler handler = bookingFeedHandler;
        handler.process(msgcontext, icx);

        log.debug("[Method Exit][process]");
        return msgcontext;
    }

    @Override
    protected Boolean suppressSchemaValidation() {
        return null;
    }

    @Override
    protected String getSchemaPath() {
        return null;
    }

    @Override
    protected String getRouterQName() {
        return null;
    }

    @Override
    protected String getRouterQCF() {
        return null;
    }

    @Override
    protected String getFTPRouterQName() {
        return null;
    }

    @Override
    protected String getFTPRouterQCF() {
        return null;
    }

    @Override
    protected String getFTPRouterBOQName() {
        return null;
    }

    @Override
    protected String getFTPRouterBOQCF() {
        return null;
    }

    @Override
    protected Boolean ftpRouterSuppressSchemaValidation() {
        return null;
    }

    @Override
    protected Boolean isFTPRoutingEnabled() {
        return null;
    }

}
