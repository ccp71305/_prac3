package com.inttra.mercury.bkfeed.transform;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.bkfeed.dao.BookingLocator;
import com.inttra.mercury.bkfeed.dao.BookingSupplementDao;
import com.inttra.mercury.bkfeed.vo.BookingSupplementDetails;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.SOCancelContract;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.bkws.validate.v1.ValidateAdditionalSync;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBRPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportCoreHeaderType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRContentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrCommentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrCommentTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrPartiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrReferencesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIHdrDateDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionIdentifiersType;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
public class CancelContractTransformer implements ContractTransformer {

    private BookingLocator bookingLocator;
    private EnrichmentService enrichmentService;
    private BookingSupplementDao bookingSupplementDao;

    @Inject
    public CancelContractTransformer(EnrichmentService enrichmentService,
                                     BookingLocator bookingLocator,
                                     BookingSupplementDao bookingSupplementDao) throws Exception {
        this.enrichmentService = enrichmentService;
        this.bookingLocator = bookingLocator;
        this.bookingSupplementDao = bookingSupplementDao;

    }

    @Override
    public BookingDetail getBookingMessage(CBookingVO bookingVO) throws Exception {
        CancelMessage cancelMessage = getBookingCancelMessage(bookingVO);
        String bookingId = null;
        if (bookingVO.getProceesorType() == NDataFeedSubType.SO_CUSTOMER) {
            SOCancelContract soCancelContract = getSOCancelContract(cancelMessage);
            soCancelContract.setXmlPayload(Utils.marshalAnnotatedObject(bookingVO.getPartnerObj()));

            bookingId = bookingLocator.getBookingId(soCancelContract.getInttraReference()) != null ?
                    bookingLocator.getBookingId(soCancelContract.getInttraReference()) : Utils.getNewBookingId();
            return Utils.getBookingDetail(bookingId, soCancelContract,
                    enrichmentService.getEnrichedAttributes(cancelMessage), false);
        } else {
            bookingId = bookingLocator.getBookingId(cancelMessage.getInttraReference()) != null ?
                    bookingLocator.getBookingId(cancelMessage.getInttraReference()) : Utils.getNewBookingId();
            return Utils.getBookingDetail(bookingId, cancelMessage,
                    enrichmentService.getEnrichedAttributes(cancelMessage), false);
        }
    }

    public CancelMessage getBookingCancelMessage(CBookingVO bookingVO) throws Exception {

        if (bookingVO == null || bookingVO.getPartnerObj() == null && !(bookingVO.getPartnerObj() instanceof ExportBRPartInt)) {
            throw new Exception("Invalid ExportBRPartInt message");
        }
        CancelMessage cancelMessage = new CancelMessage();
        ExportBRPartInt exportBRPartInt = (ExportBRPartInt) bookingVO.getPartnerObj();
        ValidateAdditionalSync harmObj = bookingVO.getHarmObj();

        if (exportBRPartInt.getHeader() != null) {
            setHeaderValues(cancelMessage, exportBRPartInt.getHeader());
        }

        setChannel(cancelMessage, harmObj);
        setBookingState();

        if (exportBRPartInt.getTransactions() != null && exportBRPartInt.getTransactions().getTransaction() != null
                && exportBRPartInt.getTransactions().getTransaction().getContent() != null) {
            PIBRContentType content = exportBRPartInt.getTransactions().getTransaction().getContent();
            if (content.getProperties() != null) {
                PIBRPropertiesType properties = content.getProperties();


                // set Booking Identifiers (Contract Verion & InttraReferenceNumber)
                setBookingIdentifiers(cancelMessage, properties.getBRTransactionIdentifiers());

                // set Booking Dates
                setBookingDates(cancelMessage, properties.getBRTransactionDate());

                // set general comments
                setGeneralComments(cancelMessage, properties.getComments());

                // set Transaction Contact
                setTransactionContact(cancelMessage, properties.getBRTransactionContact());

            }

            if (content.getDetails() != null) {
                PIBRDetailsType details = content.getDetails();

                // setShipmentId
                setShipmentId(cancelMessage, details.getReferences());

                // set inttrareferencenumber
                setInttraReferenceNumber(cancelMessage, details.getReferences());

                // set carrier reference number
                setCarrierReferenceNumber(cancelMessage, details.getReferences());

                // set header Party
                setHeaderParties(cancelMessage, details.getParties());


            }
        }

        supplementBookingContract(cancelMessage, bookingVO);
        return cancelMessage;
    }

    private SOCancelContract getSOCancelContract(CancelMessage cancelMessage) {
        SOCancelContract soCancelContract  = new SOCancelContract();
        soCancelContract.setSenderID(cancelMessage.getSenderID());
        soCancelContract.setPayloadID(cancelMessage.getPayloadID());
        soCancelContract.setChannel(cancelMessage.getChannel());
        soCancelContract.setMessageDate(cancelMessage.getMessageDate());
        soCancelContract.setCreationDate(cancelMessage.getCreationDate());
        soCancelContract.setInttraReference(cancelMessage.getInttraReference());
        soCancelContract.setCarrierReferenceNumber(cancelMessage.getCarrierReferenceNumber());
        soCancelContract.setShipmentId(cancelMessage.getShipmentId());
        soCancelContract.setTransactionContact(cancelMessage.getTransactionContact());
        soCancelContract.setGeneralComments(cancelMessage.getGeneralComments());
        soCancelContract.setParties(cancelMessage.getParties());
        soCancelContract.setGlobalId(cancelMessage.getGlobalId());
        return  soCancelContract;
    }

    private void setCarrierReferenceNumber(CancelMessage cancelMessage, PIBRHdrReferencesType references) {
        cancelMessage.setCarrierReferenceNumber(ExportBRHelper.getNamedReferenceValue(references, PIBRHdrReferenceTypeValues.BOOKING_NUMBER));
    }

    private void setInttraReferenceNumber(CancelMessage cancelMessage, PIBRHdrReferencesType references) {
        cancelMessage.setInttraReference(ExportBRHelper.getInttraReferenceNumber(references));
    }

    private void setChannel(CancelMessage cancelMessage, ValidateAdditionalSync harmObj) {
        cancelMessage.setChannel(Utils.getMessageChannel(harmObj));
    }

    private void setShipmentId(CancelMessage cancelMessage, PIBRHdrReferencesType references) {
        cancelMessage.setShipmentId(ExportBRHelper.getNamedReferenceValue(references, PIBRHdrReferenceTypeValues.SHIPMENT_ID));
    }

    private void setHeaderValues(CancelMessage cancelMessage, ExportCoreHeaderType exportCoreHeaderType) {
        cancelMessage.setSenderID(Strings.nullToEmpty(exportCoreHeaderType.getSenderId()));
        cancelMessage.setPayloadID(Strings.nullToEmpty(exportCoreHeaderType.getPayloadId()));
    }

    private void setBookingState() {
        // Bookingstate is set by default for cancel message
    }

    private void setBookingIdentifiers(CancelMessage cancelMessage, List<PITransactionIdentifiersType> transactionIdentifiers) {
        cancelMessage.setInttraReference(Strings.nullToEmpty(Utils.getInttraReferenceNumber(transactionIdentifiers)));
        cancelMessage.setContractVersion(Strings.nullToEmpty(Utils.getCurrentVersionIdentifier(transactionIdentifiers)));
    }


    private void setBookingDates(CancelMessage cancelMessage, List<PIHdrDateDetailsType> transactionDateList) {
        cancelMessage.setMessageDate(Utils.getBookingDate(transactionDateList, PISIHdrDateTypeValues.MESSAGE_DATE));
    }

    private void setGeneralComments(CancelMessage cancelMessage, PIBRPropertiesType.Comments comments) {
        if (comments != null && comments.getComment() != null && !comments.getComment().isEmpty()) {
            List<String> commentList = comments.getComment().stream().filter(cmt -> PIBRHdrCommentTypeValues.GENERAL_COMMENTS.equals(cmt.getType()))
                    .filter(Objects::nonNull).map(PIBRHdrCommentType::getValue).collect(Collectors.toList());
            cancelMessage.setGeneralComments(commentList);
        }

    }

    private void setTransactionContact(CancelMessage cancelMessage, PIContactType contact) {
        cancelMessage.setTransactionContact(Utils.getTransactionContact(contact));
    }

    private void setHeaderParties(CancelMessage cancelMessage, PIBRHdrPartiesType parties) {
        ExportBRHelper.getHeaderParties(parties).forEach(hdrPaty -> {
            cancelMessage.addTransactionParty(hdrPaty);
        });
    }

    private void supplementBookingContract(CancelMessage contract, CBookingVO bookingVO) {
        BookingSupplementDetails supplementDetails = bookingSupplementDao.getBookingSupplementDetails(bookingVO);
        if (supplementDetails != null) {
            if (supplementDetails.getVersionDate() != null) {
                contract.setCreationDate(new Date(supplementDetails.getVersionDate()));
            }
        }
    }
}
