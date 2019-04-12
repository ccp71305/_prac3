/*
 * @author rvk002
 */
package com.inttra.mercury.ejb.bkfeed.bean;

import javax.annotation.Resource;

import com.inttra.mercury.CPartnerIntegratorListener;
import com.inttra.mercury.bkfeed.handler.impl.CBookingFeedHandler;
import com.inttra.mercury.common.EException;
import com.inttra.mercury.ejb.shared.handler.IFeedHandler;
import com.inttra.mercury.ejb.shared.util.CMessageContext;
import com.inttra.mercury.shared.ilog.CILogContext;
import lombok.extern.slf4j.Slf4j;

/**
 * The Class CListenerBean.
 *
 * @author rvk002
 */
@Slf4j
public class CBookingFeedMDB extends CPartnerIntegratorListener
{

	/**
	 * Process the Text message received.
	 *
	 * @param msgcontext the msgcontext
	 * @param icx the icx
	 * @return the c message context
	 * @throws EException the e exception
	 */
	protected CMessageContext process(CMessageContext msgcontext, CILogContext icx) throws EException
	{

		log.debug("[Method Entry][process]");

		String dataFeedType;

		dataFeedType = msgcontext.getDataFeedType().toString();

		IFeedHandler handler= CBookingFeedHandler.getInstance();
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
