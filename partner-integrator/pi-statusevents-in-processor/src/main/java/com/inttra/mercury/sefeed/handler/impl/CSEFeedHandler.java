/*
 * @author sja002
 */
package com.inttra.mercury.sefeed.handler.impl;

import com.google.inject.Inject;
import com.inttra.mercury.common.exception.EDataSupplementationException;
import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.exception.EPersistence;
import com.inttra.mercury.common.exception.ETransformPayloadException;
import com.inttra.mercury.common.handler.CFeedHandler;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportCoreHeaderType;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportSEPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.PIMatchedCoreTransactionType;
import com.inttra.mercury.common.util.CMessageContext;
import com.inttra.mercury.sefeed.service.CContainerEvent;
import com.inttra.mercury.sefeed.service.CSEFeedService;
import com.inttra.mercury.sefeed.util.CContentVO;
import com.inttra.mercury.sefeed.util.CSEFeedHelper;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Slf4j
public class CSEFeedHandler extends CFeedHandler {

    private CSEFeedService service;

    @Inject
    public CSEFeedHandler(CSEFeedService seFeedService) {
        this.service = seFeedService;
    }

    public void processMessage(final CMessageContext messageContext) throws EException {
        log.debug("[Method Entry][process]");
        try {
            final BigDecimal headerId = messageContext.getTransactionId();
            final Long startTime = new Date().getTime();
            log.debug("Message processing started for transaction Id:" + headerId);
            final CSEFeedHelper helper = CSEFeedHelper.getInstance();

            final CContentVO contentVO = service.getSEDetails(headerId.toString());

            final ExportSEPartInt.Transactions transactions = helper.getKewillTransactions(contentVO);
            final ExportCoreHeaderType header = getHeader(messageContext);
            final ExportSEPartInt exportData = helper.getExportSEPayload(header, transactions);

            final String payload = marshalAnnotatedObject(exportData);

            CContainerEvent se = new CContainerEvent();
            List<PIMatchedCoreTransactionType> lst = exportData.getTransactions().getTransaction().getContent().getProperties().getMatchedCoreTransactions().getTransaction();

            String bkInttraref = getRef(lst, "Booking", "INTTRAReference");
            if (bkInttraref != null) {
                se.setBkInttraReferenceNumber(bkInttraref);
            }

            String siInttraref = getRef(lst, "ShippingInstruction", "INTTRAReference");
            if (siInttraref != null) {
                se.setSiInttraReferenceNumber(siInttraref);
            }

            String equipIdentifier = exportData.getTransactions().getTransaction().getContent().getDetails().getEquipmentIdentifier();
            se.setEquipmentIdentifier(equipIdentifier);

            se.setMessage(payload);
            se.setSeId("111");

            service.save(se);


            log.info("Payload ->" + payload);


            messageContext.setPartnerPayload(payload);

            final Long endTime = new Date().getTime();
            log.debug("Message processing finished for transaction Id:" + headerId + " took" + (endTime - startTime) + " milli seconds");
        } catch (EDataSupplementationException e) {
            log.error("Data supplementation exception in Status Event MDB ", e);
            throw e;
        } catch (EPersistence e) {
            log.error("Error in DB connection from Status Event MDB ", e);
            throw e;
        } catch (Exception e) {
            log.error("Unexcepted Exception in Status Event MDB", e);
            final ETransformPayloadException exception = new ETransformPayloadException();
            exception.setStackTrace(exception.getStackTrace());
            throw exception;
        }
        log.debug("[Method Exit][process]");
    }

    private String getRef(List<PIMatchedCoreTransactionType> transactionType, String prod, String ref) {
        for (PIMatchedCoreTransactionType transType : transactionType) {
            if (transType.getType().value().value().equals(prod)) {
                if (transType.getIdentifiers().getType().value().value().equals(ref)) {
                    return transType.getIdentifiers().getValue();
                }
            }
        }
        return null;
    }
}