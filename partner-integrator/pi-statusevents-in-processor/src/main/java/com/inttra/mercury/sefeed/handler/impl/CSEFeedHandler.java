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
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIMatchedCoreTransactionType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIMatchedCoreTransactionsType;
import com.inttra.mercury.common.util.CMessageContext;
import com.inttra.mercury.sefeed.service.CContainerEvent;
import com.inttra.mercury.sefeed.service.CSEFeedService;
import com.inttra.mercury.sefeed.util.CContentVO;
import com.inttra.mercury.sefeed.util.CSEFeedHelper;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.UUID;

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
            final Long startTime = new Date().getTime();
            final BigDecimal headerId = messageContext.getTransactionId();
            log.debug("Message processing started for transaction Id:" + headerId);

            final CContentVO contentVO = service.getSEDetails(headerId.toString());
            final ExportSEPartInt exportData = buildCannonical(contentVO, messageContext);
            CContainerEvent se = buildPersistObject(exportData);
            service.save(se);

            messageContext.setPartnerObject(exportData);
            final Long endTime = new Date().getTime();
            log.debug("Message processing finished for transaction Id:" + headerId + " took" + (endTime - startTime) + " milli seconds");
        } catch (EDataSupplementationException e) {
            log.error("Data supplementation exception in Status Event MDB ", e);
            throw e;
        } catch (EPersistence e) {
            log.error("Error in DB connection from Status Event MDB ", e);
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            log.error("Unexcepted Exception in Status Event MDB", e);
            final ETransformPayloadException exception = new ETransformPayloadException();
            exception.setStackTrace(exception.getStackTrace());
            throw exception;
        }
        log.debug("[Method Exit][process]");
    }

    private ExportSEPartInt buildCannonical(CContentVO contentVO, CMessageContext messageContext) throws EDataSupplementationException {
        final CSEFeedHelper helper = CSEFeedHelper.getInstance();
        final ExportSEPartInt.Transactions transactions = helper.getKewillTransactions(contentVO);
        final ExportCoreHeaderType header = getHeader(messageContext);
        return helper.getExportSEPayload(header, transactions);
    }

    private CContainerEvent buildPersistObject(ExportSEPartInt exportData) throws EException {
        CContainerEvent containerEvent = new CContainerEvent();
        final String payload = marshalAnnotatedObject(exportData);
        log.debug("Payload ->" + payload);
        PIMatchedCoreTransactionsType coreTransactionsType =
                exportData.getTransactions().getTransaction().getContent().getProperties().getMatchedCoreTransactions();
        if (coreTransactionsType != null) {
            List<PIMatchedCoreTransactionType> lst = coreTransactionsType.getTransaction();
            String bkInttraref = getMainReferenceValue(lst, "Booking");
            if (bkInttraref != null) {
                containerEvent.setBkInttraReferenceNumber(bkInttraref);
            }
            String siInttraref = getMainReferenceValue(lst, "ShippingInstruction");
            if (siInttraref != null) {
                containerEvent.setSiInttraReferenceNumber(siInttraref);
            }
        }

        List<PIEventReferenceType> eventRefs = exportData.getTransactions().getTransaction().getContent().getDetails().getEventDetails().getEventReferences().getReference();
        for(PIEventReferenceType refType : eventRefs){
            if (refType.getType().value().value().equals("BookingNumber")) {
                containerEvent.setBookingNumber(refType.getValue());
            }
            if (refType.getType().value().value().equals("BillOfLadingNumber")) {
                containerEvent.setBookingNumber(refType.getValue());
            }
        }
        String equipIdentifier = exportData.getTransactions().getTransaction().getContent().getDetails().getEquipmentIdentifier();
        containerEvent.setEquipmentIdentifier(equipIdentifier);
        containerEvent.setMessage(payload);
        containerEvent.setId(UUID.randomUUID().toString());
        return containerEvent;
    }


    private String getMainReferenceValue(List<PIMatchedCoreTransactionType> transactionType, String prod) {
        for (PIMatchedCoreTransactionType transType : transactionType) {
            if (transType.getType().value().value().equals(prod)) {
                if (transType.getIdentifiers().getType().value().value().equals("INTTRAReference")) {
                    return transType.getIdentifiers().getValue();
                }
            }
        }
        return null;
    }
}