package com.inttra.mercury.bkfeed.transform;

import com.google.common.base.Strings;
import com.inttra.mercury.bkfeed.transform.mapping.EnumMapper;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBCPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportCoreHeaderType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCContentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrDateDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCMessageStateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrCommentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrCommentTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIHdrDateDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionIdentifiersType;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class ConfirmPendingContractTransformer implements ContractTransformer {

    private ConfirmPendingMessage confirmPendingMessage;
    private ExportBCPartInt exportBCPartInt;

    public ConfirmPendingContractTransformer(Object exportBCPartInt) throws Exception {
        if(exportBCPartInt instanceof ExportBCPartInt) {
            this.exportBCPartInt = (ExportBCPartInt) exportBCPartInt;
        }
        else {
            throw new Exception("Invalid ExportBRPartInt message");
        }
    }

    @Override
    public BookingDetail getBookingMessage() {
        confirmPendingMessage = new ConfirmPendingMessage();

        if(exportBCPartInt.getHeader() != null) {
            setHeaderValues(exportBCPartInt.getHeader());
        }

        if(exportBCPartInt.getTransactions() != null && exportBCPartInt.getTransactions().getTransaction() != null
                && exportBCPartInt.getTransactions().getTransaction().getContent() != null) {
            PIBCContentType content = exportBCPartInt.getTransactions().getTransaction().getContent();
            if (content.getProperties() != null) {

                PIBCPropertiesType properties = content.getProperties();

                // set booking state
                setBookingState(properties.getBCTransactionState());

                // set Booking Identifiers (Contract Verion & InttraReferenceNumber)
                setBookingIdentifiers(properties.getBCTransactionIdentifiers());

                // set Booking Dates
                setBookingDates(properties.getBCTransactionDate());

                //  setTotals
                setTotals(properties.getControlTotals());

                // set cargo indicators
                setCargoTypeIndicators(properties.getNatureOfCargo());

                // set ServiceType
                setServiceType(properties.getServiceType());

                // set MoveType
                setMoveType(properties.getMoveType());

                // set general comments
                setGeneralComments(properties.getComments());

                // set Transaction Contact
                setTransactionContact(properties.getBCTransactionContact());

                // set header locations
                setHeaderLocations(properties.getLocations());

                // set complaince details
                setComplainceDetails(properties.getComplianceDetails());

                // set charge(party)
                setCharges(properties.getCharges());

            }
        }

        return Utils.getBookingDetail(confirmPendingMessage);
    }

    private void setHeaderValues(ExportCoreHeaderType exportCoreHeaderType) {
        confirmPendingMessage.setSenderID(Strings.nullToEmpty(exportCoreHeaderType.getSenderId()));
        confirmPendingMessage.setPayloadID(Strings.nullToEmpty(exportCoreHeaderType.getPayloadId()));
    }

    private void setBookingState(PIBCMessageStateTypeValues stateTypeValues) {
       confirmPendingMessage.setBookingState(EnumMapper.getInstance().getEnumObject(stateTypeValues));
    }

    private void setBookingIdentifiers(List<PITransactionIdentifiersType> transactionIdentifiers) {
        confirmPendingMessage.setInttraReference(Strings.nullToEmpty(Utils.getInttraReferenceNumber(transactionIdentifiers)));
    }


    private void setBookingDates(List<PIBCHdrDateDetailsType> transactionDateList) {
        confirmPendingMessage.setCreationDate(getBookingDate(transactionDateList, PIBCHdrDateTypeValues.CREATION_DATE));
        confirmPendingMessage.setMessageDate(getBookingDate(transactionDateList, PIBCHdrDateTypeValues.MESSAGE_DATE));
    }

    public Date getBookingDate(List<PIBCHdrDateDetailsType> transactionDateList, PIBCHdrDateTypeValues dateType) {
        if(transactionDateList != null && !transactionDateList.isEmpty()) {
            return transactionDateList.stream().filter(date -> dateType.equals(date.getType())).filter(Objects::nonNull)
                    .map(date -> Date.builder().dateValue(date.getValue()).dateFormat(DateFormat.valueOf(date.getFormat().value())).build())
                    .findFirst().orElse(null);
        }
        return null;
    }

    private void setGeneralComments(PIBRPropertiesType.Comments comments) {
        if(comments != null && comments.getComment() != null && !comments.getComment().isEmpty()) {
            List<String> commentList = comments.getComment().stream().filter(cmt -> PIBRHdrCommentTypeValues.GENERAL_COMMENTS.equals(cmt.getType()))
                    .filter(Objects::nonNull).map(PIBRHdrCommentType::getValue).collect(Collectors.toList());
            bookingRequestContract.setGeneralComments(commentList);
        }

    }

    private void setTransactionContact(PIContactType contact) {
        bookingRequestContract.setTransactionContact(Utils.getTransactionContact(contact));
    }


}
