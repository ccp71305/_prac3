package com.inttra.mercury.bkfeed.transform;

import com.google.common.base.Strings;
import com.inttra.mercury.bkfeed.transform.mapping.EnumMapper;
import com.inttra.mercury.bkfeed.transform.mapping.ReferenceTypeMapper;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ReferenceType;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.common.schema.bkws.validate.v1.ValidateAdditionalSync;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBCPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportCoreHeaderType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCContentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrCommentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrCommentTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrDateDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrPartiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrReferencesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCMessageStateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionIdentifiersType;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class DeclineReplaceContractTransformer implements ContractTransformer {

    private ExportBCPartInt exportBCPartInt;
    private ValidateAdditionalSync harmObj;
    private DeclineReplaceMessage declineReplaceMessage;
    private EnrichmentService enrichmentService;

    public DeclineReplaceContractTransformer(CBookingVO bookingVO, EnrichmentService enrichmentService) throws Exception {
        if(bookingVO != null && bookingVO.getPartnerObj() != null && bookingVO.getPartnerObj() instanceof ExportBCPartInt) {
            this.exportBCPartInt = (ExportBCPartInt) bookingVO.getPartnerObj();
            this.harmObj = bookingVO.getHarmObj();
            this.enrichmentService = enrichmentService;
        }
        else {
            throw new Exception("Invalid ExportBCPartInt message");
        }
    }

    @Override
    public BookingDetail getBookingMessage() {
        declineReplaceMessage = new DeclineReplaceMessage();

        if(exportBCPartInt.getHeader() != null) {
            setHeaderValues(exportBCPartInt.getHeader());
        }

        setChannel(harmObj);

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

                // set general comments
                setGeneralComments(properties.getComments());

                // set Transaction Contact
                setTransactionContact(properties.getBCTransactionContact());
            }

            if(content.getDetails() != null) {
                PIBCDetailsType details = content.getDetails();

                // set references
                setReferences(details.getReferences());

                // setShipmentId
                setShipmentId(details.getReferences());

                // set header Party
                setHeaderParties(details.getParties());
            }
        }

        EnrichedAttributes enrichedAttributes = enrichmentService.getEnrichedAttributes(declineReplaceMessage);
        return Utils.getBookingDetail(declineReplaceMessage, enrichedAttributes);
    }

    private void setShipmentId(PIBCHdrReferencesType references) {
       // No reference for SHIPMENT_ID in BCHDRReferenceType
    }

    private void setChannel(ValidateAdditionalSync harmObj) {
        declineReplaceMessage.setChannel(Utils.getMessageChannel(harmObj));
    }

    private void setHeaderValues(ExportCoreHeaderType exportCoreHeaderType) {
        declineReplaceMessage.setSenderID(Strings.nullToEmpty(exportCoreHeaderType.getSenderId()));
        declineReplaceMessage.setPayloadID(Strings.nullToEmpty(exportCoreHeaderType.getPayloadId()));
    }

    private void setBookingState(PIBCMessageStateTypeValues stateTypeValues) {
        declineReplaceMessage.setBookingState(EnumMapper.getInstance().getEnumObject(stateTypeValues));
    }

    private void setBookingIdentifiers(List<PITransactionIdentifiersType> transactionIdentifiers) {
        declineReplaceMessage.setInttraReference(Strings.nullToEmpty(Utils.getInttraReferenceNumber(transactionIdentifiers)));
    }


    private void setBookingDates(List<PIBCHdrDateDetailsType> transactionDateList) {
        declineReplaceMessage.setCreationDate(ExportBCHelper.getBookingDate(transactionDateList, PIBCHdrDateTypeValues.CREATION_DATE));
        declineReplaceMessage.setMessageDate(ExportBCHelper.getBookingDate(transactionDateList, PIBCHdrDateTypeValues.MESSAGE_DATE));
    }

    private void setGeneralComments(PIBCPropertiesType.Comments comments) {
        if(comments != null && comments.getComment() != null && !comments.getComment().isEmpty()) {
            List<String> commentList = comments.getComment().stream().filter(cmt -> PIBCHdrCommentTypeValues.GENERAL_COMMENTS.equals(cmt.getType()))
                    .filter(Objects::nonNull).map(PIBCHdrCommentType::getValue).collect(Collectors.toList());
            declineReplaceMessage.setGeneralComments(commentList);
        }

    }

    private void setTransactionContact(PIContactType contact) {
        declineReplaceMessage.setTransactionContact(Utils.getTransactionContact(contact));
    }

    private void setReferences(PIBCHdrReferencesType references) {
        if(references != null && references.getReference() != null) {
            references.getReference().stream().filter(Objects::nonNull).forEach(piReference -> {
                if(piReference != null  && piReference.getType() != null) {
                    ReferenceType referenceType = ReferenceTypeMapper.getInstance().getReferenceType(piReference.getType().value());
                    if(referenceType != null) {
                        BCReference reference = BCReference.builder()
                                .referenceType(BCReferenceType.valueOf(referenceType.toString()))
                                .referenceValue(piReference.getValue())
                                .dateFormat(Utils.getDateFormat(piReference.getDateFormat()))
                                .expiryDate(piReference.getExpiryDate())
                                .issueDate(piReference.getIssueDate())
                                .build();
                        declineReplaceMessage.addReference(reference);
                    }
                }
            });
        }
    }

    private void setHeaderParties(PIBCHdrPartiesType parties) {
        if(parties != null && parties.getParty() != null) {
            parties.getParty().forEach(hdrParty  -> {
                if(hdrParty != null) {
                    TransactionParty transactionParty = ExportBCHelper.getHeaderParty(hdrParty);
                    if(transactionParty != null) {
                        declineReplaceMessage.addTransactionParty(transactionParty);
                    }
                }
            });
        }
    }


}
