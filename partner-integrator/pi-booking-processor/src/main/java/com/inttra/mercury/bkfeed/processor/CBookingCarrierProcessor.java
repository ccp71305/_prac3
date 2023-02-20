package com.inttra.mercury.bkfeed.processor;


import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.processor.CProcessorVO;
import com.inttra.mercury.common.processor.IFeedProcessor;
import com.inttra.mercury.common.schema.bkws.validate.v1.ValidateAdditionalSync;
import com.inttra.mercury.common.schema.bkws.validate.v1.ValidateAdditionalSyncContentType;
import com.inttra.mercury.common.schema.bkws.validate.v1.ValidateAdditionalSyncTransactionType;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBCPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportPIBCTransactionType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCContentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartiesWithAccessType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionTypeValues;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * This processor class is responsible for
 * populating the ExportBCPartInt object with
 * values from harmonization payload and missing
 * details fetched from database
 *
 * @author sni002
 * @version last updated : Jul 26, 2013
 * @since Jul 7,2013
 */
@Slf4j
public class CBookingCarrierProcessor implements IFeedProcessor {
    final String DELIMITER = " ";
    final int MAX_LENGTH = 1024;


    public static IFeedProcessor getInstance() {
        return new CBookingCarrierProcessor();
    }

    /**
     * Function is invopid from BookingFeedHandler to process
     * carrier booking feed.The Final ExportBCPartInt is populated
     * and set to BookingVO.This final payload is later
     * marshalled into the Kewill payload for carrier feeds.
     *
     * @param processorVO
     */
    public CProcessorVO process(CProcessorVO processorVO) {
        log.debug("[Method Entry][CBookingCarrierProcessor:process]");
        CBookingVO bookingVO = (CBookingVO) processorVO;
        ValidateAdditionalSync validateAdditionalSync = bookingVO.getHarmObj();
        ExportBCPartInt exportBCKewill = new ExportBCPartInt();
        exportBCKewill.setHeader(bookingVO.getExportHeader());
        populateTransaction(exportBCKewill, validateAdditionalSync, bookingVO);
        bookingVO.setPartnerObj(exportBCKewill);

        log.debug("[Method Exit][CBookingCarrierProcessor:process]");
        return bookingVO;
    }

    /**
     * Function to populate the transaction element
     *
     * @param exportBCKewill
     * @param validateAdditionalSync
     * @param bookingVO
     */
    private void populateTransaction(ExportBCPartInt exportBCKewill,
                                     ValidateAdditionalSync validateAdditionalSync, CBookingVO bookingVO) {
        log
                .debug("[Method Entry][CBookingCarrierProcessor:populateTransaction]");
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
                ExportPIBCTransactionType exportPIBCTransactionType = new ExportPIBCTransactionType();

                exportPIBCTransactionType
                        .setCoreTransactionType(PITransactionTypeValues.BOOKING_CONFIRMATION);
                exportPIBCTransactionType
                        .setContentSchemaVersion(IBookingFeedConstants.EXPORT_BC_CONTENT_SCHEMA_VERSION);

                PIPartiesWithAccessType piPartiesWithAccessType = populatePartiesWithAccess(
                        exportBCKewill, bookingVO);
                ExportBCPartInt.Transactions transactions = new ExportBCPartInt.Transactions();
                if (null != piPartiesWithAccessType) {
                    exportPIBCTransactionType
                            .setPartiesWithAccess(piPartiesWithAccessType);
                }
                if (null != validateAdditionalSyncTransactionType
                        .getContent()) {
                    PIBCContentType piBCContentType = new PIBCContentType();
                    //populate the content section of xml
                    populateContent(piBCContentType,
                            validateAdditionalSyncTransactionType.getContent(),
                            bookingVO);
                    exportPIBCTransactionType.setContent(piBCContentType);

                }
                transactions.setTransaction(exportPIBCTransactionType);
                exportBCKewill.setTransactions(transactions);
            }
        }
    }

    /**
     * Function to populate Content
     *
     * @param piBCContentType
     * @param validateAdditionalSyncContentType
     * @param bookingVO
     */

    private void populateContent(
            PIBCContentType piBCContentType,
            ValidateAdditionalSyncContentType validateAdditionalSyncContentType,
            CBookingVO bookingVO) {
        log.debug("[Method Entry][CBookingCarrierProcessor:populateContent]");
        if (null != validateAdditionalSyncContentType.getProperties()) {
            PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
            CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType,
                    validateAdditionalSyncContentType.getProperties(),
                    bookingVO);
            piBCContentType.setProperties(piBCPropertiesType);
        }
        if (null != validateAdditionalSyncContentType.getDetails()) {
            PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
            CBookingCarrierDetailsBuilder.populateDetails(piBCDetailsType, validateAdditionalSyncContentType
                    .getDetails(), bookingVO);
            piBCContentType.setDetails(piBCDetailsType);
        }
        log.debug("[Method Exit][CBookingCarrierProcessor:populateContent]");
    }


    /**
     * Function to populate partiesWithAccess in exportBCKewill These values are
     * fetched from DB and is set to CBookingVO prior to this call.
     *
     * @param exportBCKewill
     * @param bookingVO
     * @return PIPartiesWithAccessType
     */
    private PIPartiesWithAccessType populatePartiesWithAccess(
            ExportBCPartInt exportBCKewill, CBookingVO bookingVO) {
        log
                .debug("[Method Entry][CBookingCarrierProcessor:populatePartiesWithAccess]");
        PIPartiesWithAccessType piPartiesWithAccessType = null;
        if (null != bookingVO.getPartiesWithAccess()
                && bookingVO.getPartiesWithAccess().size() > 0) {
            piPartiesWithAccessType = new PIPartiesWithAccessType();
            List<Integer> bkHarmPartyIdentifierTypeList = bookingVO
                    .getPartiesWithAccess();
            for (Integer bkHarmPartyIdentifierType : bkHarmPartyIdentifierTypeList) {
                PIPartyIdentifierType tempPIPartyIdentifierType = new PIPartyIdentifierType();

                tempPIPartyIdentifierType
                        .setType(PIPartyIdentifierTypeValues.INTTRA_COMPANY_ID);
                tempPIPartyIdentifierType.setValue(bkHarmPartyIdentifierType
                        .toString());
                piPartiesWithAccessType.getPartyIdentifier().add(
                        tempPIPartyIdentifierType);
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierProcessor:populatePartiesWithAccess]");
        return piPartiesWithAccessType;

    }

}
