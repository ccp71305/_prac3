/*
 * @author rvk002
 */
package com.inttra.mercury.common.listener;

import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.util.CMessageContext;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;

@Slf4j
public abstract class CPartnerIntegratorListener {


    public final void processMessage(String message, HashMap<String, Object> jmsParamMap) throws EException {
        log.debug("[Method Entry][processMessage]");
        log.debug("[MESSAGE] {}", message);

        CMessageContext messageContext = null;
        try {
            long startTime = System.currentTimeMillis();
            messageContext = readMessage(message);
            log.info("Processing {} message with TransactionId : {} , DataFeedSubType : {} , LogId : {}",
                    messageContext.getDataFeedType(),
                    messageContext.getTransactionId(),
                    messageContext.getDataFeedSubType(),
                    messageContext.getLogId());

            /*
             * Transforming the message to partner payload
			 */
            messageContext = transformMessage(message, messageContext);
            log.info("Processed {} message with TransactionId : {} in {}ms", messageContext.getDataFeedType(), messageContext.getTransactionId(), (System.currentTimeMillis() - startTime));
        } catch (Throwable e) {
            handleException(messageContext, e);
        }
        log.debug("[Method Exit][processMessage]");
    }

    private void handleException(CMessageContext messageContext, Throwable e) throws EException {
        String error = "Exception processing " + messageContext.getDataFeedType()
                + " message with TransactionId : " + messageContext.getTransactionId() + " ";
        log.error(error, e);
        throw new EException(e);
    }

    private CMessageContext readMessage(String message) throws EException {
        log.debug("[Method Entry][readMessage]");
        CMessageContext messageContext;
        messageContext = CMessageContext.getMessageContext(message);
        log.debug("[Method Exit][readMessage]");
        return messageContext;
    }

    private CMessageContext transformMessage(String message, CMessageContext messageContext) throws EException {
        log.debug("[Method Entry][transformMessage]");
        messageContext = process(message, messageContext);
        log.info("Message with LogId : {} : Transformed", messageContext.getLogId() != null ? messageContext.getLogId() : 0);
        log.debug("[Method Exit][transformMessage]");
        return messageContext;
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
