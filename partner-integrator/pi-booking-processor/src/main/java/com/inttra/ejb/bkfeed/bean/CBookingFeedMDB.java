/*
 * @author rvk002
 */
package com.inttra.ejb.bkfeed.bean;

import javax.annotation.Resource;

import com.inttra.CPartnerIntegratorListener;
import com.inttra.bkfeed.handler.impl.CBookingFeedHandler;
import com.inttra.common.EException;
import com.inttra.common.mq.jms.IJMSConstants;
import com.inttra.ejb.shared.handler.IFeedHandler;
import com.inttra.ejb.shared.util.CMessageContext;
import com.inttra.shared.ilog.CILogContext;
import lombok.extern.slf4j.Slf4j;

/**
 * The Class CListenerBean.
 *
 * @author rvk002
 */
@Slf4j
public class CBookingFeedMDB extends CPartnerIntegratorListener
{

	/** The _bo q name. */
    @Resource(name = "bkfeed_boqname")
    protected String                _boQName                = IJMSConstants.DEFAULT_BACKOUT_QUEUE_NAME;

    /**
     * The JNDI name of the connection factory for the backout queue. This will
     * be used instead of the caller mapping if specified.
     */
    @Resource(name = "bkfeed_boqcf")
    protected String                _boQCF                  = null;

    /** The suppress schema val. */
    @Resource(name = "bkfeed_suppressSchemaValidation")
    protected Boolean       suppressSchemaVal   = false;

    /** The schema path. */
    @Resource(name = "bkfeed_schemaPath")
    protected String        schemaPath;

    /** The router q name. */
    @Resource(name = "bkfeed_routerqname")
    protected String        routerQName         = IJMSConstants.DEFAULT_BACKOUT_QUEUE_NAME;

    /**
     * The JNDI name of the connection factory for the backout queue. This will
     * be used instead of the caller mapping if specified.
     */
    @Resource(name = "bkfeed_routerqcf")
    protected String        routerQCF           = null;

    /** The FTP Router Error Queue Name. */
    @Resource(name = "bkfeed_ftprouter_boqname")
    protected String ftpRouterBOQName = IJMSConstants.DEFAULT_BACKOUT_QUEUE_NAME;
    
    /**
     * The JNDI name of the connection factory for the FTP router backout queue.
     * This will be used instead of the caller mapping if specified.
     */
    @Resource(name = "bkfeed_ftprouter_boqcf")
    protected String ftpRouterBOQCF = null;
    
    /** The FTP Router Queue Name. */
    @Resource(name = "bkfeed_ftp_routerqname")
    protected String ftpRouterQName = IJMSConstants.DEFAULT_BACKOUT_QUEUE_NAME;
    
    /**
     * The JNDI name of the connection factory for the FTP router backout queue.
     * This will be used instead of the caller mapping if specified.
     */
    @Resource(name = "bkfeed_ftp_routerqcf")
    protected String ftpRouterQCF = null;
    
    @Resource(name = "bkfeed_ftpRouterSuppressSchemaValidation")
    protected boolean ftpRouterSuppressSchemaValidate = false;

    @Resource(name = "bkfeed_ftpRoutingSwitch")
    protected boolean ftpRoutingSwitch = true;
    
	/** The context. */
	//@Resource
	//private MessageDrivenContext	context;

	/*
	 * (non-Javadoc)
	 *
	 * @see com.inttra.shared.async.CListenerBase#getMessageDrivenContext()
	 */
	//@Override
	//protected MessageDrivenContext getMessageDrivenContext()
	//{

	//	return context;
	//}

	/*
	 * (non-Javadoc)
	 *
	 * @see com.inttra.shared.async.CListenerBase#getQueueJNDI()
	 */
	//@Override
	public String getQueueJNDI()
	{
		return null;
	}



	/*
	 * (non-Javadoc)
	 *
	 * @see com.inttra.shared.async.CListenerBase#initImpl()
	 */
	//@Override
	protected void initImpl()
	{

	}

	/**
	 * Process the Text message received.
	 *
	 * @param msgcontext the msgcontext
	 * @param icx the icx
	 * @return the c message context
	 * @throws EException the e exception
	 */
	@Override
	protected CMessageContext process(CMessageContext msgcontext, CILogContext icx) throws EException
	{

		log.debug("[Method Entry][process]");

		String dataFeedType;
		/* JPV
		CHandlerFactory factory;
		IFeedHandler handler;

		dataFeedType = msgcontext.getDataFeedType().toString();

		factory = CHandlerFactory.getInstance();
		handler = factory.getHandler(dataFeedType);
		handler.process(msgcontext, icx);
		*/

		IFeedHandler handler = CBookingFeedHandler.getInstance();
		handler.process(msgcontext, icx);

		log.debug("[Method Exit][process]");
		return msgcontext;
	}


	/*
	 * (non-Javadoc)
	 *
	 * @see com.inttra.shared.async.CListenerBase#uninitImpl()
	 */
	//@Override
	protected void uninitImpl()
	{

	}

	//@Override
	protected String getBOQName() {
	    return _boQName;
	}

	//@Override
	protected String getBOQCF() {
	    return _boQCF;
	}

	@Override
	protected String getRouterQName() {
	    return routerQName;
	}

	@Override
	protected String getRouterQCF() {
	    return routerQCF;
	}

	@Override
	protected Boolean suppressSchemaValidation() {
	    return suppressSchemaVal;
	}

	@Override
	protected String getSchemaPath() {
	    return schemaPath;
	}

    // MQs for FTP Routing
    /**
     * This method return the JNDI name of the queue of the FTP Router MDB.<br>
     * <br>
     * @return FTP Router queue - JNDI name
     */
    @Override
    protected String getFTPRouterQName() {

        return ftpRouterQName;
    }
    
    /**
     * This method returns the JNDI name of the queue Connection factory of FTP
     * Router MDB queue.<br>
     * <br>
     * @return FTP Router queue Connection factory - JNDI name
     */
    @Override
    protected String getFTPRouterQCF() {

        return ftpRouterQCF;
    }
    
    /**
     * This method returns the JNDI name of the back out queue of the FTP Router
     * MDB.<br>
     * <br>
     * @return FTP Router back out queue - JNDI name
     */
    @Override
    protected String getFTPRouterBOQName() {

        return ftpRouterBOQName;
    }
    
    /**
     * This method returns the JNDI name of the back out queue Connection
     * factory of Router FTP MDB queue.<br>
     * <br>
     * @return Router back out queue Connection factory - JNDI name
     */
    @Override
    protected String getFTPRouterBOQCF() {

        return ftpRouterBOQCF;
    }
    
    /**
     * This method return <b>true</b> if the schema validation to be suppressed
     * for FTP Partners also.<br>
     * <br>
     * @return <b>true</b> if the schema validation to be suppressed
     */
    @Override
    protected Boolean ftpRouterSuppressSchemaValidation() {

        return ftpRouterSuppressSchemaValidate;
    }

    /**
     * This method return <b>true</b> if the message payload to be send to
     * FTP Partners also.<br>
     * <br>
     * @return <b>true</b> if the message payload to be send to FTP Router.
     */
    @Override
    protected Boolean isFTPRoutingEnabled() {

        return ftpRoutingSwitch;
    }
}
