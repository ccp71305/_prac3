package com.inttra.mercury.bkfeed.transform;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.bkfeed.dao.BookingLocator;
import com.inttra.mercury.bkfeed.dao.BookingSupplementDao;
import com.inttra.mercury.bkfeed.transform.mapping.EnumMapper;
import com.inttra.mercury.bkfeed.vo.BookingSupplementDetails;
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
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrReferencesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCMessageStateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactType;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class DeclineReplaceContractTransformer implements ContractTransformer {

    private BookingLocator bookingLocator;
    private EnrichmentService enrichmentService;
    private BookingSupplementDao bookingSupplementDao;

    @Inject
    public DeclineReplaceContractTransformer(EnrichmentService enrichmentService,
                                             BookingLocator bookingLocator,
                                             BookingSupplementDao bookingSupplementDao) throws Exception {
        this.bookingLocator = bookingLocator;
        this.enrichmentService = enrichmentService;
        this.bookingSupplementDao = bookingSupplementDao;
    }

    @Override
    public BookingDetail getBookingMessage(CBookingVO bookingVO) throws Exception {
        if (bookingVO == null || bookingVO.getPartnerObj() == null || !(bookingVO.getPartnerObj() instanceof ExportBCPartInt)) {
            throw new Exception("Invalid ExportBCPartInt message");
        } else {

        }
        DeclineReplaceMessage declineReplaceMessage = new DeclineReplaceMessage();
        ValidateAdditionalSync harmObj = bookingVO.getHarmObj();
        ExportBCPartInt exportBCPartInt = (ExportBCPartInt) bookingVO.getPartnerObj();

        if (exportBCPartInt.getHeader() != null) {
            setHeaderValues(declineReplaceMessage, exportBCPartInt.getHeader());
        }

        setChannel(declineReplaceMessage, harmObj);

        if (exportBCPartInt.getTransactions() != null && exportBCPartInt.getTransactions().getTransaction() != null
                && exportBCPartInt.getTransactions().getTransaction().getContent() != null) {
            PIBCContentType content = exportBCPartInt.getTransactions().getTransaction().getContent();
            if (content.getProperties() != null) {
                PIBCPropertiesType properties = content.getProperties();

                // set booking state
                setBookingState(declineReplaceMessage, properties.getBCTransactionState());

                // set Booking Dates
                setBookingDates(declineReplaceMessage, properties.getBCTransactionDate());

                // set general comments
                setGeneralComments(declineReplaceMessage, properties.getComments());

                // set Transaction Contact
                setTransactionContact(declineReplaceMessage, properties.getBCTransactionContact());
            }

            if (content.getDetails() != null) {
                PIBCDetailsType details = content.getDetails();

                // set references
                setReferences(declineReplaceMessage, details.getReferences());

                //set carrierReferenceNumber
                setCarrierReferenceNumber(declineReplaceMessage, details.getReferences());

                // set inttrareferencenumber
                setBookingIdentifiers(declineReplaceMessage, details.getReferences());

                // setShipmentId
                setShipmentId(declineReplaceMessage, details.getReferences());

                // set header Party
                setHeaderParties(declineReplaceMessage, details.getParties());
            }
        }

        supplementBookingContract(declineReplaceMessage, bookingVO);
        BookingDetail latestVersion = bookingLocator.getLastestVersion(declineReplaceMessage.getInttraReference());
        String bookingId = latestVersion != null ? latestVersion.getBookingId() : Utils.getNewBookingId();
        EnrichedAttributes enrichedAttributes = enrichmentService.getEnrichedAttributes(declineReplaceMessage);
        boolean nonInttraBooking = latestVersion != null ? latestVersion.isNonInttraBooking() : true;
        return Utils.getBookingDetail(bookingId, declineReplaceMessage, enrichedAttributes, nonInttraBooking);
    }

    private void setCarrierReferenceNumber(DeclineReplaceMessage declineReplaceMessage, PIBCHdrReferencesType references) {
        declineReplaceMessage.setCarrierReferenceNumber(ExportBCHelper.getNamedReferenceValue(references, PIBCHdrReferenceTypeValues.BOOKING_NUMBER));
    }

    private void setBookingIdentifiers(DeclineReplaceMessage declineReplaceMessage, PIBCHdrReferencesType references) {
        declineReplaceMessage.setInttraReference(Strings.nullToEmpty(ExportBCHelper.getInttraReferenceNumber(references)));
    }

    private void setShipmentId(DeclineReplaceMessage declineReplaceMessage, PIBCHdrReferencesType references) {
        // No reference for SHIPMENT_ID in BCHDRReferenceType
    }

    private void setChannel(DeclineReplaceMessage declineReplaceMessage, ValidateAdditionalSync harmObj) {
        declineReplaceMessage.setChannel(Utils.getMessageChannel(harmObj));
    }

    private void setHeaderValues(DeclineReplaceMessage declineReplaceMessage, ExportCoreHeaderType exportCoreHeaderType) {
        declineReplaceMessage.setSenderID(Strings.nullToEmpty(exportCoreHeaderType.getSenderId()));
        declineReplaceMessage.setPayloadID(Strings.nullToEmpty(exportCoreHeaderType.getPayloadId()));
    }

    private void setBookingState(DeclineReplaceMessage declineReplaceMessage, PIBCMessageStateTypeValues stateTypeValues) {
        declineReplaceMessage.setBookingState(EnumMapper.getInstance().getEnumObject(stateTypeValues));
    }

    private void setBookingDates(DeclineReplaceMessage declineReplaceMessage, List<PIBCHdrDateDetailsType> transactionDateList) {
        declineReplaceMessage.setCreationDate(ExportBCHelper.getBookingDate(transactionDateList, PIBCHdrDateTypeValues.CREATION_DATE));
        declineReplaceMessage.setMessageDate(ExportBCHelper.getBookingDate(transactionDateList, PIBCHdrDateTypeValues.MESSAGE_DATE));
    }

    private void setGeneralComments(DeclineReplaceMessage declineReplaceMessage, PIBCPropertiesType.Comments comments) {
        if (comments != null && comments.getComment() != null && !comments.getComment().isEmpty()) {
            List<String> commentList = comments.getComment().stream().filter(cmt -> PIBCHdrCommentTypeValues.GENERAL_COMMENTS.equals(cmt.getType()))
                    .filter(Objects::nonNull).map(PIBCHdrCommentType::getValue).collect(Collectors.toList());
            declineReplaceMessage.setGeneralComments(commentList);
        }

    }

    private void setTransactionContact(DeclineReplaceMessage declineReplaceMessage, PIContactType contact) {
        declineReplaceMessage.setTransactionContact(Utils.getTransactionContact(contact));
    }

    private void setReferences(DeclineReplaceMessage declineReplaceMessage, PIBCHdrReferencesType references) {
        if (references != null && references.getReference() != null) {
            references.getReference().stream().filter(Objects::nonNull).forEach(piReference -> {
                if (piReference != null && piReference.getType() != null) {
                    ReferenceType referenceType = EnumMapper.getInstance().getEnumObject(piReference.getType());
                    if (referenceType != null) {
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

        declineReplaceMessage.setReferences(ExportBCHelper.getDistinctReferences(declineReplaceMessage.getReferences()));
    }

    private void setHeaderParties(DeclineReplaceMessage declineReplaceMessage, PIBCHdrPartiesType parties) {
        if (parties != null && parties.getParty() != null) {
            parties.getParty().forEach(hdrParty -> {
                if (hdrParty != null) {
                    TransactionParty transactionParty = ExportBCHelper.getHeaderParty(hdrParty);
                    if (transactionParty != null) {
                        declineReplaceMessage.addTransactionParty(transactionParty);
                    }
                }
            });
        }
    }

    private void supplementBookingContract(DeclineReplaceMessage contract, CBookingVO bookingVO) {
        if (Strings.isNullOrEmpty(contract.getCarrierReferenceNumber()) ||
                Strings.isNullOrEmpty(contract.getShipmentId())) {
            BookingSupplementDetails supplementDetails = bookingSupplementDao.getBookingSupplementDetails(bookingVO);
            if (supplementDetails != null) {
                if (Strings.isNullOrEmpty(contract.getCarrierReferenceNumber()) && !Strings.isNullOrEmpty(supplementDetails.getCarrierReferenceNumber())) {
                    contract.setCarrierReferenceNumber(supplementDetails.getCarrierReferenceNumber());
                    contract.addReference(new BCReference(BCReferenceType.BookingNumber, supplementDetails.getCarrierReferenceNumber()));
                }

                if (Strings.isNullOrEmpty(contract.getShipmentId()) && !Strings.isNullOrEmpty(supplementDetails.getShipmentId())) {
                    contract.setShipmentId(supplementDetails.getShipmentId());
                    contract.addReference(new BCReference(BCReferenceType.ShipmentID, supplementDetails.getShipmentId()));
                }
            }
        }
    }


}
