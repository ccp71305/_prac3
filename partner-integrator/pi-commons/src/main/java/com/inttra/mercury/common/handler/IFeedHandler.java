package com.inttra.mercury.common.handler;

import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.ilog.CILogContext;
import com.inttra.mercury.common.util.CMessageContext;

/**
 * All the service handler implementation classes must implement this interface
 *
 * @author ini002
 */

public interface IFeedHandler {


    /**
     * Process.
     *
     * @param messageContext the message context
     * @param logContext     the log context
     * @return the c message context
     * @throws EException the e exception
     */
    public CMessageContext process(CMessageContext messageContext, CILogContext logContext) throws EException;

}
