/*
 * @author rvk002
 */
package com.inttra.mercury.common.listener;

import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.ilog.NDataFeedType;
import com.inttra.mercury.common.util.CIntegratorUtil;
import com.inttra.mercury.common.util.CMessageContext;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;

@Slf4j
public abstract class CPartnerIntegratorListener {


    public final void processMessage(String message, HashMap<String, Object> jmsParamMap) throws EException {
        log.debug("[Method Entry][processMessage]");
        log.debug("[MESSAGE] " + message);

        CMessageContext messageContext = null;
        try {
            long startTime = System.currentTimeMillis();
            messageContext = readMessage(message);
            log.info("Processing message with LogId : {} -> DataFeedType : {}, DataFeedSubType : {} , TransactionId : {}",
                    messageContext.getLogId(),
                    messageContext.getDataFeedType(),
                    messageContext.getDataFeedSubType(),
                    messageContext.getTransactionId());

            /*
             * Transforming the message to partner payload
			 */
            messageContext = transformMessage(message, messageContext);

            //insert to Dynamo DB
            //stageMessage(messageContext);
            log.info("Processed message with LogId : {} in {}ms", messageContext.getLogId(), (System.currentTimeMillis() - startTime));
        } catch (Throwable e) {
            handleException(messageContext, e);
            log.error("Exception occured in Partner integrator " + e.getMessage());
        }
        log.debug("[Method Exit][processMessage]");
    }

    private void handleException(CMessageContext messageContext, Throwable e) throws EException {
        String[] errorKeyValuePair = new String[]{"feedType", messageContext.getDataFeedType().toString(), "stackTrace",
                e.getMessage() + CIntegratorUtil.getStackTrace(e)};
        //sendToErrorQueue();
        throw new EException(e);
    }

    private CMessageContext readMessage(String message) throws EException {
        log.debug("[Method Entry][readMessage]");
        CMessageContext messageContext;
        messageContext = CMessageContext.getMessageContext(message);
        archiveMessage(message, messageContext);
        log.debug("[Method Exit][readMessage]");
        return messageContext;
    }

    /**
     * Stage message (into Dynamo).
     *
     * @param messageContext the message context
     * @throws EException the e exception
     */
    private void stageMessage(CMessageContext messageContext) throws EException {
        log.info("Message with LogId : {} : Staged", messageContext.getLogId());
    }

    private CMessageContext transformMessage(String message, CMessageContext messageContext) throws EException {
        log.debug("[Method Entry][transformMessage]");
        messageContext = process(message, messageContext);
        log.info("Message with LogId : {} : Transformed", messageContext.getLogId());
        log.debug("[Method Exit][transformMessage]");
        return messageContext;
    }

    private void archiveMessage(String message, CMessageContext messageContext) {
        log.debug("[Method Entry][archiveMessage]");
        NDataFeedType dataFeedType = messageContext.getDataFeedType();
        //Archive to s3.
        log.debug("[Method Exit][archiveMessage]");
    }

    /**
     * Process.
     *
     * @param messageContext the message context
     * @return the c message context
     * @throws EException the e exception
     */
    protected abstract CMessageContext process(String message, CMessageContext messageContext) throws EException;
}
