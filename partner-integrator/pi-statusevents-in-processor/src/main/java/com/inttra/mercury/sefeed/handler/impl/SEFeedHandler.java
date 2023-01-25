/*
 * @author sja002
 */
package com.inttra.mercury.sefeed.handler.impl;

import com.google.inject.Inject;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.common.exception.EDataSupplementationException;
import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.handler.CFeedHandler;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportCoreHeaderType;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportSEPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIMatchedCoreTransactionType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIMatchedCoreTransactionsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierTransactionTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierTypeValues;
import com.inttra.mercury.common.util.CMessageContext;
import com.inttra.mercury.common.vo.ContainerEvent;
import com.inttra.mercury.common.vo.EnrichedAttributes;
import com.inttra.mercury.sefeed.dao.StatusEventHeaderInfo;
import com.inttra.mercury.sefeed.service.SEFeedService;
import com.inttra.mercury.sefeed.service.SupplementationService;
import com.inttra.mercury.sefeed.util.CContentVO;
import com.inttra.mercury.sefeed.util.CPartiesWithAccessVO;
import com.inttra.mercury.sefeed.util.CSEFeedHelper;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static java.util.stream.Collectors.toList;

@Slf4j
public class SEFeedHandler extends CFeedHandler {

    private SEFeedService service;
    private SupplementationService supplementationService;

    @Inject
    public SEFeedHandler(SEFeedService seFeedService, SupplementationService supplementationService) {
        this.service = seFeedService;
        this.supplementationService = supplementationService;
    }

    public void processMessage(final CMessageContext messageContext) throws EException {
        BigDecimal headerId = null;
        try {
            headerId = messageContext.getTransactionId();
            log.info("Processing SE inbound message with transaction id : " + headerId);
            ContainerEvent se = buildContainerEvent(headerId, messageContext);
            long startTime = System.currentTimeMillis();
            service.save(se);
            log.info("Time for Save Container Event: {}ms", (System.currentTimeMillis() - startTime));
            log.info("Successfully Processed SE message with transaction id : " + headerId);
        } catch (EDataSupplementationException e1) {
            log.error("Error Processing SE message - Data Error {}", headerId, e1);
        } catch (Exception ex) {
            log.error("Error Processing SE message {}", headerId, ex);
            throw new EException(ex);
        }
    }

    private ContainerEvent buildContainerEvent(BigDecimal headerId, CMessageContext messageContext) throws Exception {
        StatusEventHeaderInfo statusEventHeaderInfo = service.getStatusEventHeaderInfo(headerId.toString());
        Booking booking = null;
        long startTime = System.currentTimeMillis();
        try {
            booking = service.getBooking(statusEventHeaderInfo);
            log.info("Time for Get Booking: {}ms", (System.currentTimeMillis() - startTime));
        } catch (Exception ex) {
            log.warn("Error - Time for Get Booking: {}ms", (System.currentTimeMillis() - startTime));
            log.warn("Error while reading Booking :", ex);
        }
        startTime = System.currentTimeMillis();
        final CContentVO contentVO = service.getContent(headerId.toString(), booking, statusEventHeaderInfo);
        log.info("Time to Build contentVO: {}ms", (System.currentTimeMillis() - startTime));
        startTime = System.currentTimeMillis();
        final ExportSEPartInt exportData = buildCannonical(contentVO, messageContext);
        log.info("Time to Build ExportSEPartInt: {}ms", (System.currentTimeMillis() - startTime));
        startTime = System.currentTimeMillis();
        supplementationService.supplementStatusEventsExport(exportData, contentVO, statusEventHeaderInfo, booking);
        log.info("Time for SupplementStatusEventsExport: {}ms", (System.currentTimeMillis() - startTime));
        messageContext.setPartnerObject(exportData);
        startTime = System.currentTimeMillis();
        ContainerEvent containerEvent = buildPersistObject(exportData, contentVO);
        log.info("Time for BuildPersistObject: {}ms", (System.currentTimeMillis() - startTime));
        return containerEvent;
    }

    private ExportSEPartInt buildCannonical(CContentVO contentVO, CMessageContext messageContext) throws EDataSupplementationException {
        final CSEFeedHelper helper = CSEFeedHelper.getInstance();
        final ExportSEPartInt.Transactions transactions = helper.getKewillTransactions(contentVO);
        final ExportCoreHeaderType header = getHeader(messageContext);
        return helper.getExportSEPayload(header, transactions);
    }

    private ContainerEvent buildPersistObject(ExportSEPartInt exportData, CContentVO contentVO) throws EException {
        ContainerEvent containerEvent = new ContainerEvent();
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
        for (PIEventReferenceType refType : eventRefs) {
            if (refType.getType().value().value().equals("BookingNumber")) {
                containerEvent.setBookingNumber(refType.getValue().toUpperCase());
            }
            if (refType.getType().value().value().equals("BillOfLadingNumber")) {
                containerEvent.setBlNumber(refType.getValue().toUpperCase());
            }
        }
        String equipIdentifier = exportData.getTransactions().getTransaction().getContent().getDetails().getEquipmentIdentifier();
        containerEvent.setEquipmentIdentifier(equipIdentifier.toUpperCase());
        containerEvent.setMessage(payload);
        containerEvent.setCarrierId(contentVO.getCarrierId());
        containerEvent.setId(UUID.randomUUID().toString());
        containerEvent.setExpiresOn(calcExpiresOn());
        setEnrichedAttributes(exportData, contentVO, containerEvent);
        return containerEvent;
    }

    private final java.util.Date calcExpiresOn() {
        OffsetDateTime expiresOn = OffsetDateTime.now().plusDays(400);
        return java.util.Date.from(expiresOn.toInstant());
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


    private void setEnrichedAttributes(ExportSEPartInt exportData, CContentVO contentVO, ContainerEvent containerEvent) {
        List<String> lst = exportData.getTransactions()
                .getTransaction().getContent()
                .getProperties()
                .getPartiesWithAccess()
                .getPartyIdentifier().stream()
                .filter(x -> x.getType() == PIPartyIdentifierTypeValues.INTTRA_COMPANY_ID)
                .map(PIPartyIdentifierType::getValue)
                .collect(toList());

        List<String> lst_wo_4f = contentVO.getProperties()
                .getParties().stream()
                .filter(x -> x.getTransactionType() != PIPartyIdentifierTransactionTypeValues.FF)
                .map(CPartiesWithAccessVO::getPartyIdentifierValue)
                .collect(toList());

        String eventCode = exportData.getTransactions()
                .getTransaction().getContent()
                .getDetails()
                .getEventDetails()
                .getEventType()
                .getEventCode()
                .getValue();
        EnrichedAttributes enrichedAttributes = new EnrichedAttributes(lst, eventCode, lst_wo_4f);
        containerEvent.setEnrichedAttributes(enrichedAttributes);
    }
}
