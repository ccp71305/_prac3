package com.inttra.mercury.watermill.booking.transformer;

import com.e2open.watermill.proto.logistics.BookingConfirmation;
import com.e2open.watermill.proto.logistics.BookingConfirmationChangeEvent;
import com.e2open.watermill.proto.logistics.BookingConfirmationTransaction;
import com.e2open.watermill.proto.logistics.BookingParties;
import com.e2open.watermill.proto.logistics.Contact;
import com.e2open.watermill.proto.logistics.PartyDetails;
import com.google.inject.Inject;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCCharge;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.Split;
import com.inttra.mercury.booking.inbound.confirmation.types.BCPendingReasonType;
import com.inttra.mercury.booking.inbound.confirmation.types.SplitReason;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.ManifestFiler;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.watermill.booking.type.BookingResponseTypeMap;
import com.inttra.mercury.watermill.booking.type.BookingStateMap;
import com.inttra.mercury.watermill.booking.type.ChannelTypeMap;
import com.inttra.mercury.watermill.booking.type.ChargeTypeMap;
import com.inttra.mercury.watermill.booking.type.ContactTypeMap;
import com.inttra.mercury.watermill.booking.type.ManifestFilerTypeMap;
import com.inttra.mercury.watermill.booking.type.MoveTypeMap;
import com.inttra.mercury.watermill.booking.type.PartyTypeMap;
import com.inttra.mercury.watermill.booking.type.PendingReasonTypeMap;
import com.inttra.mercury.watermill.booking.type.ReferenceTypeMap;
import com.inttra.mercury.watermill.booking.type.ServiceTypeMap;
import com.inttra.mercury.watermill.booking.type.SplitReasonTypeMap;

import java.util.List;
import java.util.UUID;

public class BKConfirmProtobufTransformer {

    private final CargoTransformer cargoTransformer;
    private final EquipmentTransformer equipmentTransformer;
    private final LocationTransformer locationTransformer;
    private final TransportLegTransformer transportLegTransformer;

    @Inject
    public BKConfirmProtobufTransformer(CargoTransformer cargoTransformer, EquipmentTransformer equipmentTransformer,
                                        LocationTransformer locationTransformer, TransportLegTransformer transportLegTransformer) {
        this.cargoTransformer = cargoTransformer;
        this.equipmentTransformer = equipmentTransformer;
        this.locationTransformer = locationTransformer;
        this.transportLegTransformer = transportLegTransformer;
    }

    public BookingConfirmationChangeEvent transform(ConfirmPendingMessage confirm) {
        String payloadId = UUID.randomUUID().toString();
        BookingConfirmationTransaction bookingConfirmationTransaction = buildBookingConfirmationTransaction(confirm);
        String primaryKey = buildPrimaryKey(confirm);
        BookingConfirmation.Builder bookingConfirmationBuilder = BookingConfirmation.newBuilder()
                .setTransaction(bookingConfirmationTransaction)
                .setVersion(payloadId);
        bookingConfirmationBuilder = bookingConfirmationBuilder.setPrimaryKey(primaryKey);
        BookingConfirmation bookingConfirmation = bookingConfirmationBuilder.build();
        return BookingConfirmationChangeEvent.newBuilder()
                .setMessageId(payloadId)
                .addUpserts(bookingConfirmation).build();
    }

    private String buildPrimaryKey(ConfirmPendingMessage confirm) {
        return confirm.getInttraReference();
    }

    public BookingConfirmationTransaction buildBookingConfirmationTransaction(ConfirmPendingMessage confirm) {
        BookingConfirmationTransaction.Builder confirmBuilder = BookingConfirmationTransaction.newBuilder()
                .setBookingState(BookingStateMap.resolve(confirm.getBookingState()))
                .setInttraReferenceNumber(confirm.getInttraReference())
                .setCarrierReferenceNumber(confirm.getCarrierReferenceNumber())
                .setBookingResponseType(BookingResponseTypeMap.resolve(confirm.getBookingResponseType()))
                .setMessageDate(TransformerHelper.buildDateTime(confirm.getMessageDate().getLocalDateTime()))
                .setCreationDate(TransformerHelper.buildDateTime(confirm.getCreationDate().getLocalDateTime()));

        if (confirm.getVgmDueDate() != null) {
            confirmBuilder.setVgmDueDate(TransformerHelper.buildDateTime(confirm.getVgmDueDate().getLocalDateTime()));
        }
        if (confirm.getSiDueDate() != null) {
            confirmBuilder.setSiDueDate(TransformerHelper.buildDateTime(confirm.getSiDueDate().getLocalDateTime()));
        }
        setTransactionContact(confirmBuilder, confirm.getTransactionContact());

        if (confirm.getGeneralComments() != null)
            confirmBuilder.addAllGeneralComments(confirm.getGeneralComments());

        if (confirm.getCarrierCommoditySummary() != null)
            confirmBuilder.addAllCarrierCommoditySummary(confirm.getCarrierCommoditySummary());

        if (confirm.getCarrierHazardousSummary() != null)
            confirmBuilder.addAllCarrierHazardousSummary(confirm.getCarrierHazardousSummary());

        if (confirm.getVesselRateOfExchange() != null)
            confirmBuilder.addAllVesselRateOfExchange(confirm.getVesselRateOfExchange());

        if (confirm.getCarrierTermsAndConditions() != null)
            confirmBuilder.addAllCarrierTermsAndConditions(confirm.getCarrierTermsAndConditions());

        if (confirm.getCarrierReasonForChange() != null)
            confirmBuilder.addAllCarrierReasonForChange(confirm.getCarrierReasonForChange());

        List<TransactionParty> parties = confirm.getParties();

        for (TransactionParty party : parties) {
            PartyDetails partyDetails = TransformerHelper.buildPartyDetails(party);
            BookingConfirmationTransaction.Party p = BookingConfirmationTransaction.Party.newBuilder().setParty(partyDetails)
                    .setPartyType(PartyTypeMap.resolve(party.getPartyRole()))
                    .build();
            confirmBuilder.putParties(PartyTypeMap.resolve(party.getPartyRole()).getNumber(), p);
        }
        confirmBuilder.setPartiesWithAccess(buildBookingParties(confirm));

        List<Leg> legs = confirm.getTransportLegs();
        transportLegTransformer.transform(legs, confirmBuilder);

        List<Location> locations = confirm.getTransactionLocations();
        locationTransformer.transform(confirmBuilder, locations);
        confirmBuilder.setMoveType(MoveTypeMap.resolve(confirm.getMoveType()));
        confirmBuilder.setServiceType(ServiceTypeMap.resolve(confirm.getServiceType()));

        List<BCReference> references = confirm.getReferences();
        if(references != null) {
            for (BCReference reference : references) {
                BookingConfirmationTransaction.Reference.Builder refBuilder = BookingConfirmationTransaction.Reference.newBuilder()
                        .setReferenceType(ReferenceTypeMap.resolve(reference.getReferenceType()))
                        .setReferenceValue(reference.getReferenceValue());
                if (reference.getIssueDateLocalDateTime() != null) {
                    refBuilder.setIssueDate(TransformerHelper.buildDateTime(reference.getIssueDateLocalDateTime()));
                }
                if (reference.getExpiryDateLocalDateTime() != null) {
                    refBuilder.setExpiryDate(TransformerHelper.buildDateTime(reference.getExpiryDateLocalDateTime()));
                }
                confirmBuilder.addReferences(refBuilder.build());
            }
        }

        List<PackageDetails> packageDetails = confirm.getPackageDetails();
        cargoTransformer.transform(confirmBuilder, packageDetails);
        List<Equipment> equipments = confirm.getEquipments();
        equipmentTransformer.transform(confirmBuilder, equipments);

        List<BCCharge> acknowledgedCharges = confirm.getAcknowledgedCharges();
        if(acknowledgedCharges != null) {
            for (BCCharge charge : acknowledgedCharges) {
                BookingConfirmationTransaction.AcknowledgedCharge.Builder acknowledgedChargeBuilder =
                        BookingConfirmationTransaction.AcknowledgedCharge.newBuilder();
                if (charge.getChargeType() != null) {
                    acknowledgedChargeBuilder.setChargeType(ChargeTypeMap.resolve(charge.getChargeType()));
                }
                if (charge.getChargeNote() != null) {
                    acknowledgedChargeBuilder.setChargeNote(charge.getChargeNote());
                }
                confirmBuilder.addAcknowledgedCharges(acknowledgedChargeBuilder.build());
            }
        }

        if (confirm.getPendingReason() != null) {
            for (BCPendingReasonType pendingReasonType : confirm.getPendingReason()) {
                confirmBuilder.addPendingReason(PendingReasonTypeMap.resolve(pendingReasonType));
            }
        }
        if (confirm.getPendingDescription() != null) {
            confirmBuilder.setPendingDescription(confirm.getPendingDescription());
        }

        if (confirm.getChannel() != null) {
            confirmBuilder.setChannel(ChannelTypeMap.resolve(confirm.getChannel()));
        }

        confirmBuilder.setSplitIndicator(confirm.isSplit());

        Split split = confirm.getSplitDetails();
        if (split != null) {
            BookingConfirmationTransaction.Split.Builder builder = BookingConfirmationTransaction.Split.newBuilder();
            builder.setSplitDescription(split.getDescription());
            builder.setSplitSpecifics(split.getComments());

            for (SplitReason splitReason : split.getSplitReason()) {
                BookingConfirmationTransaction.SplitReason.Builder splitReasonBuilder = BookingConfirmationTransaction.SplitReason.newBuilder();
                splitReasonBuilder.setSplitReasonType(SplitReasonTypeMap.resolve(splitReason)).build();
                builder.addSplitReason(splitReasonBuilder.build());
            }
            confirmBuilder.setSplitDetails(builder.build());
        }

        ManifestFiler manifestFiler = confirm.getComplianceDetails();
        if (manifestFiler != null) {
            BookingConfirmationTransaction.ManifestFiler.Builder builder = BookingConfirmationTransaction.ManifestFiler.newBuilder();
            if (manifestFiler.getFiler() != null)
                builder.setFiler(ManifestFilerTypeMap.resolve(manifestFiler.getFiler()));
            if (manifestFiler.getFilerID() != null)
                builder.setFilerId(manifestFiler.getFilerID());
            confirmBuilder.setComplianceDetails(builder.build());
        }

        return confirmBuilder.build();
    }

    private BookingParties buildBookingParties(ConfirmPendingMessage confirm) {
        List<TransactionParty> parties = confirm.getParties();
        BookingParties.Builder partiesWithAccessBuilder =
                BookingParties.newBuilder();
        for (TransactionParty party : parties) {
            if (party.calcPartyRole() == PartyRole.Booker) {
                partiesWithAccessBuilder.setBooker(party.getPartyINTTRACompanyId());
            } else if (party.calcPartyRole() == PartyRole.Carrier) {
                partiesWithAccessBuilder.setCarrier(party.getPartyINTTRACompanyId());
            } else if (party.calcPartyRole() == PartyRole.Shipper) {
                partiesWithAccessBuilder.setShipper(party.getPartyINTTRACompanyId());
            } else if (party.calcPartyRole() == PartyRole.Consignee) {
                partiesWithAccessBuilder.setConsignee(party.getPartyINTTRACompanyId());
            } else if (party.calcPartyRole() == PartyRole.MessageRecipient) {
                partiesWithAccessBuilder.setMessageRecipient(party.getPartyINTTRACompanyId());
            } else if (party.calcPartyRole() == PartyRole.MainNotifyParty) {
                partiesWithAccessBuilder.setMainNotifyParty(party.getPartyINTTRACompanyId());
            } else if (party.calcPartyRole() == PartyRole.FreightPayer) {
                partiesWithAccessBuilder.setFreightPayer(party.getPartyINTTRACompanyId());
            } else if (party.calcPartyRole() == PartyRole.BookingOffice) {
                partiesWithAccessBuilder.setBookingOffice(party.getPartyINTTRACompanyId());
            } else if (party.calcPartyRole() == PartyRole.ContractParty) {
                partiesWithAccessBuilder.setContractParty(party.getPartyINTTRACompanyId());
            } else if (party.calcPartyRole() == PartyRole.FirstAdditionalNotifyParty) {
                partiesWithAccessBuilder.setFirstAdditionalNotifyParty(party.getPartyINTTRACompanyId());
            } else if (party.calcPartyRole() == PartyRole.Forwarder) {
                partiesWithAccessBuilder.setForwarder(party.getPartyINTTRACompanyId());
            } else if (party.calcPartyRole() == PartyRole.SecondAdditionalNotifyParty) {
                partiesWithAccessBuilder.setSecondAdditionalNotifyParty(party.getPartyINTTRACompanyId());
            }
        }
        return partiesWithAccessBuilder.build();
    }

    private void setTransactionContact(BookingConfirmationTransaction.Builder confirmBuilder,
                                       com.inttra.mercury.booking.model.Common.Artifacts.Contact contact) {
        if(contact != null) {
            Contact.Builder protoContactBuilder = Contact.newBuilder();
            if(contact.getName() != null)
                protoContactBuilder.setName(contact.getName());
            if(contact.getContactType() != null)
                protoContactBuilder.setContactType(ContactTypeMap.resolve(contact.getContactType()));
            if(contact.getEmails() != null)
                protoContactBuilder.addAllEmails(contact.getEmails());
            if(contact.getFaxes() != null)
                protoContactBuilder.addAllEmails(contact.getFaxes());
            if(contact.getPhones() != null)
                protoContactBuilder.addAllEmails(contact.getPhones());
            confirmBuilder.setTransactionContact(protoContactBuilder.build());
        }
    }
}