package com.inttra.mercury.ejb.shared.handler;

import com.inttra.mercury.common.EException;
import com.inttra.mercury.ejb.shared.util.CMessageContext;
import com.inttra.mercury.shared.ilog.CILogContext;

/**
 * All the service handler implementation classes must implement this interface
 * @author ini002
 *
 */

public interface IFeedHandler {
	
	

	/**
	 * Process.
	 *
	 * @param messageContext the message context
	 * @param logContext the log context
	 * @return the c message context
	 * @throws EException the e exception
	 */
	public CMessageContext process(CMessageContext messageContext, CILogContext logContext) throws EException;

}
