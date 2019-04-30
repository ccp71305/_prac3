package com.inttra.mercury.bkfeed.transform;

import com.google.common.base.Strings;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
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

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class CancelContractTransformer implements ContractTransformer {

    private CancelMessage cancelMessage;
    private ExportBRPartInt exportBRPartInt;
    private EnrichmentService enrichmentService;

    public CancelContractTransformer(CBookingVO bookingVO, EnrichmentService enrichmentService) throws Exception {
        if(bookingVO != null && bookingVO.getPartnerObj() != null && bookingVO.getPartnerObj() instanceof ExportBRPartInt) {
            this.exportBRPartInt = (ExportBRPartInt) bookingVO.getPartnerObj();
            this.enrichmentService = enrichmentService;
        }
        else {
            throw new Exception("Invalid ExportBRPartInt message");
        }
    }
    @Override
    public BookingDetail getBookingMessage() {
        cancelMessage = new CancelMessage();

        if(exportBRPartInt.getHeader() != null) {
            setHeaderValues(exportBRPartInt.getHeader());
        }

        setBookingState();

        if(exportBRPartInt.getTransactions() != null && exportBRPartInt.getTransactions().getTransaction() != null
                && exportBRPartInt.getTransactions().getTransaction().getContent() != null) {
            PIBRContentType content = exportBRPartInt.getTransactions().getTransaction().getContent();
            if (content.getProperties() != null) {
                PIBRPropertiesType properties = content.getProperties();


                // set Booking Identifiers (Contract Verion & InttraReferenceNumber)
                setBookingIdentifiers(properties.getBRTransactionIdentifiers());

                // set Booking Dates
                setBookingDates(properties.getBRTransactionDate());

                // set general comments
                setGeneralComments(properties.getComments());

                // set Transaction Contact
                setTransactionContact(properties.getBRTransactionContact());

            }

            if(content.getDetails() != null) {
                PIBRDetailsType details = content.getDetails();

                // setShipmentId
                setShipmentId(details.getReferences());

                // set header Party
                setHeaderParties(details.getParties());


            }
        }

        EnrichedAttributes enrichedAttributes = enrichmentService.getEnrichedAttributes(cancelMessage);
        return Utils.getBookingDetail(cancelMessage, enrichedAttributes);
    }

    private void setShipmentId(PIBRHdrReferencesType references) {
        cancelMessage.setShipmentId(ExportBRHelper.getNamedReferenceValue(references, PIBRHdrReferenceTypeValues.SHIPMENT_ID));
    }

    private void setHeaderValues(ExportCoreHeaderType exportCoreHeaderType) {
        cancelMessage.setSenderID(Strings.nullToEmpty(exportCoreHeaderType.getSenderId()));
        cancelMessage.setPayloadID(Strings.nullToEmpty(exportCoreHeaderType.getPayloadId()));
    }

    private void setBookingState() {
        // Todo: Set state
    }

    private void setBookingIdentifiers(List<PITransactionIdentifiersType> transactionIdentifiers) {
        cancelMessage.setInttraReference(Strings.nullToEmpty(Utils.getInttraReferenceNumber(transactionIdentifiers)));
        cancelMessage.setContractVersion(Strings.nullToEmpty(Utils.getCurrentVersionIdentifier(transactionIdentifiers)));
    }


    private void setBookingDates(List<PIHdrDateDetailsType> transactionDateList) {
        cancelMessage.setCreationDate(Utils.getBookingDate(transactionDateList, PISIHdrDateTypeValues.CREATION_DATE));
        cancelMessage.setMessageDate(Utils.getBookingDate(transactionDateList, PISIHdrDateTypeValues.MESSAGE_DATE));
    }

    private void setGeneralComments(PIBRPropertiesType.Comments comments) {
        if(comments != null && comments.getComment() != null && !comments.getComment().isEmpty()) {
            List<String> commentList = comments.getComment().stream().filter(cmt -> PIBRHdrCommentTypeValues.GENERAL_COMMENTS.equals(cmt.getType()))
                    .filter(Objects::nonNull).map(PIBRHdrCommentType::getValue).collect(Collectors.toList());
            cancelMessage.setGeneralComments(commentList);
        }

    }

    private void setTransactionContact(PIContactType contact) {
        cancelMessage.setTransactionContact(Utils.getTransactionContact(contact));
    }

    private void setHeaderParties(PIBRHdrPartiesType parties) {
        ExportBRHelper.getHeaderParties(parties).forEach(hdrPaty -> {
            cancelMessage.addTransactionParty(hdrPaty);
        });
    }
}
