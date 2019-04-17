package com.inttra.mercury.bkfeed.processor;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.processor.CProcessorVO;
import com.inttra.mercury.common.processor.IFeedProcessor;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.bkws.validate.v1.PropertiesType;
import com.inttra.mercury.common.schema.bkws.validate.v1.ValidateAdditionalSync;
import com.inttra.mercury.common.schema.bkws.validate.v1.ValidateAdditionalSyncContentType;
import com.inttra.mercury.common.schema.bkws.validate.v1.ValidateAdditionalSyncTransactionType;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBRPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportPIBRTransactionType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRContentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartiesWithAccessType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionTypeValues;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * The Base class for Customer data feed The elements common to booking and SO
 * are populated within this class
 *
 * @author srh002
 * @version last updated : Jul 7, 2013
 * @since Jul 7,2013
 */
@Slf4j
public abstract class CBKCustomerProcessor implements IFeedProcessor {

    final int MAX_LENGTH = 1024;

    protected abstract void populateProperties(
            PIBRPropertiesType keBRPropertiesType,
            PropertiesType bkHarmPropertiesType, CBookingVO bookingVO);

    protected abstract void populateDetails(PIBRDetailsType keBRDetailsType,
                                            DetailsType bkHarmDetailsType, CBookingVO bookingVO);

    /**
     * Function is invoked from CBookingFeedHandler to process customer booking
     * feed.The Final ExportBRPartInt is populated and set to BookingVO.This
     * final payload is later marshalled into the Kewill payload for customer
     * feeds.
     *
     * @param processorVO
     */
    public CProcessorVO process(CProcessorVO processorVO) {
        log.debug("[Method Entry][CBKCustomerProcessor:process]");
        CBookingVO bookingVO = null;
        if (processorVO instanceof CBookingVO) {
            bookingVO = (CBookingVO) processorVO;
            ValidateAdditionalSync validateAdditionalSync = bookingVO.getHarmObj();
            ExportBRPartInt exportBRKewill = new ExportBRPartInt();
            exportBRKewill.setHeader(bookingVO.getExportHeader());
            populateTransaction(exportBRKewill, validateAdditionalSync, bookingVO);
            bookingVO.setPartnerObj(exportBRKewill);
        }
        log.debug("[Method Exit][CBKCustomerProcessor:process]");
        return bookingVO;
    }

    /**
     * Function to populate the transaction element This is common for both SO
     * and Booking.
     */
    private void populateTransaction(ExportBRPartInt exportBRKewill,
                                     ValidateAdditionalSync validateAdditionalSync, CBookingVO bookingVO) {

        log.debug("[Method Entry][CBKustomerProcessor:populateTransaction]");

        if (null != validateAdditionalSync.getIPayloadBody()
                && null != validateAdditionalSync.getIPayloadBody()
                .getTransactions()
                && null != validateAdditionalSync.getIPayloadBody()
                .getTransactions().getTransaction()
                && !validateAdditionalSync.getIPayloadBody().getTransactions()
                .getTransaction().isEmpty()) {
            ValidateAdditionalSyncTransactionType validateAdditionalSyncTransactionType = validateAdditionalSync
                    .getIPayloadBody().getTransactions().getTransaction()
                    .get(0);

            if (null != validateAdditionalSyncTransactionType) {
                ExportPIBRTransactionType exportPIBRTransactionType = new ExportPIBRTransactionType();
                exportPIBRTransactionType
                        .setCoreTransactionType(PITransactionTypeValues.BOOKING_REQUEST);
                exportPIBRTransactionType
                        .setContentSchemaVersion(IBookingFeedConstants.EXPORT_BR_CONTENT_SCHEMA_VERSION);
                PIPartiesWithAccessType kePartiesWithAccessType = populatePartiesWithAccess(
                        exportBRKewill, bookingVO);

                if (null != kePartiesWithAccessType) {
                    exportPIBRTransactionType
                            .setPartiesWithAccess(kePartiesWithAccessType);
                }
                ExportBRPartInt.Transactions transactions = new ExportBRPartInt.Transactions();
                /** Populating element <Content> */
                if (null != validateAdditionalSyncTransactionType.getContent()) {
                    PIBRContentType keBRContentType = new PIBRContentType();
                    populateContent(keBRContentType,
                            validateAdditionalSyncTransactionType.getContent(),
                            bookingVO);
                    exportPIBRTransactionType.setContent(keBRContentType);
                }
                transactions.setTransaction(exportPIBRTransactionType);
                exportBRKewill.setTransactions(transactions);
            }
        }
        log.debug("[Method Entry][CBKustomerProcessor:populateTransaction]");
    }

    /**
     * Function to populate the header element This is common for both SO and
     * Booking.This is retrieved from harmonization payload.
     */
    private void populateContent(
            PIBRContentType keBRContentType,
            ValidateAdditionalSyncContentType validateAdditionalSyncContentType,
            CBookingVO bookingVO) {

        log.debug("[Method Entry][CBKCustomerProcessor:populateContent]");
        if (null != validateAdditionalSyncContentType.getProperties()) {
            PIBRPropertiesType keBRPropertiesType = new PIBRPropertiesType();
            populateProperties(keBRPropertiesType,
                    validateAdditionalSyncContentType.getProperties(),
                    bookingVO);
            keBRContentType.setProperties(keBRPropertiesType);
        }
        if (null != validateAdditionalSyncContentType.getDetails()) {
            PIBRDetailsType keBRDetailsType = new PIBRDetailsType();
            populateDetails(keBRDetailsType,
                    validateAdditionalSyncContentType.getDetails(), bookingVO);
            keBRContentType.setDetails(keBRDetailsType);
        }
        log.debug("[Method Exit][CBKCustomerProcessor:populateContent]");
    }

    /**
     * Function to populate partiesWithAccess in exportBRKewill These values are
     * fetched from DB and is set to CBookingVO prior to this call.
     *
     * @param exportBRKewill
     * @param bookingVO
     * @return PIPartiesWithAccessType
     */
    protected PIPartiesWithAccessType populatePartiesWithAccess(
            ExportBRPartInt exportBRKewill, CBookingVO bookingVO) {

        log.debug("[Method Entry][CBKustomerProcessor:populatePartiesWithAccess]");
        PIPartiesWithAccessType kePartiesWithAccessType = null;

        if (null != bookingVO.getPartiesWithAccess()
                && bookingVO.getPartiesWithAccess().size() > 0) {
            kePartiesWithAccessType = new PIPartiesWithAccessType();
            List<Integer> bkHarmPartyIdentifierTypeList = bookingVO
                    .getPartiesWithAccess();
            for (Integer bkHarmPartyIdentifierType : bkHarmPartyIdentifierTypeList) {
                PIPartyIdentifierType tempPIPartyIdentifierType = new PIPartyIdentifierType();

                tempPIPartyIdentifierType
                        .setType(PIPartyIdentifierTypeValues.INTTRA_COMPANY_ID);
                tempPIPartyIdentifierType.setValue(bkHarmPartyIdentifierType
                        .toString());
                kePartiesWithAccessType.getPartyIdentifier().add(
                        tempPIPartyIdentifierType);
            }
        }
        log.debug("[Method Exit][CBKCustomerProcessor:populatePartiesWithAccess]");
        return kePartiesWithAccessType;
    }

    /**
     * return instance of class passed
     *
     * @param <T>
     * @param clazz
     * @param obj
     * @return
     */
    public <T> T getObject(Class<T> clazz, T obj) {

        if (obj == null) {
            try {
                return clazz.newInstance();
            } catch (Exception e) {
                log.debug(e.getMessage());
            }
        }
        return obj;
    }
}
