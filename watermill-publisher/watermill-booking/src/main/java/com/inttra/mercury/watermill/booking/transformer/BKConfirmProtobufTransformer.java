package com.inttra.mercury.watermill.booking.transformer;

import com.e2open.watermill.proto.logistics.BookingAdditionalMetadata;
import com.e2open.watermill.proto.logistics.BookingConfirmation;
import com.e2open.watermill.proto.logistics.BookingConfirmationChangeEvent;
import com.e2open.watermill.proto.logistics.BookingConfirmationTransaction;
import com.e2open.watermill.proto.logistics.MultiVersionParties;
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
import com.inttra.mercury.watermill.booking.model.WatermillBookingDetail;
import com.inttra.mercury.watermill.booking.type.BookingResponseTypeMap;
import com.inttra.mercury.watermill.booking.type.BookingStateMap;
import com.inttra.mercury.watermill.booking.type.ChannelTypeMap;
import com.inttra.mercury.watermill.booking.type.ChargeTypeMap;
import com.inttra.mercury.watermill.booking.type.ManifestFilerTypeMap;
import com.inttra.mercury.watermill.booking.type.MoveTypeMap;
import com.inttra.mercury.watermill.booking.type.PendingReasonTypeMap;
import com.inttra.mercury.watermill.booking.type.ReferenceTypeMap;
import com.inttra.mercury.watermill.booking.type.ServiceTypeMap;
import com.inttra.mercury.watermill.booking.type.SplitReasonTypeMap;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

public class BKConfirmProtobufTransformer {

    private final CargoTransformer cargoTransformer;
    private final EquipmentTransformer equipmentTransformer;
    private final LocationTransformer locationTransformer;
    private final CarriageTransformer carriageTransformer;
    private final PartyTransformer partyTransformer;

    @Inject
    public BKConfirmProtobufTransformer(CargoTransformer cargoTransformer, EquipmentTransformer equipmentTransformer,
                                        LocationTransformer locationTransformer, CarriageTransformer carriageTransformer,
                                        PartyTransformer partyTransformer) {
        this.cargoTransformer = cargoTransformer;
        this.equipmentTransformer = equipmentTransformer;
        this.locationTransformer = locationTransformer;
        this.carriageTransformer = carriageTransformer;
        this.partyTransformer = partyTransformer;
    }

    public BookingConfirmationChangeEvent transform(ConfirmPendingMessage confirm, List<TransactionParty> notificationParties, WatermillBookingDetail bookingDetail) {
        String payloadId = UUID.randomUUID().toString();
        BookingConfirmationTransaction bookingConfirmationTransaction = buildBookingConfirmationTransaction(confirm,notificationParties,bookingDetail);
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

    public BookingConfirmationTransaction buildBookingConfirmationTransaction(ConfirmPendingMessage confirm, List<TransactionParty> notificationParties, WatermillBookingDetail bookingDetail) {
        BookingConfirmationTransaction.Builder confirmBuilder = BookingConfirmationTransaction.newBuilder()
                .setBookingState(BookingStateMap.resolve(confirm.getBookingState()))
                .setInttraReferenceNumber(confirm.getInttraReference());

        if (confirm.getBookingResponseType() != null) {
            confirmBuilder.setBookingResponseType(BookingResponseTypeMap.resolve(confirm.getBookingResponseType()));
        }
        if (confirm.getCarrierReferenceNumber() != null) {
            confirmBuilder.setCarrierReferenceNumber(confirm.getCarrierReferenceNumber());
        }
        if (confirm.getMessageDate() != null && confirm.getMessageDate().getLocalDateTime() != null) {
            confirmBuilder.setMessageDate(TransformerHelper.buildDateTime(confirm.getMessageDate().getLocalDateTime()));
        }
        if (confirm.getCreationDate() != null && confirm.getCreationDate().getLocalDateTime() != null) {
            confirmBuilder.setCreationDate(TransformerHelper.buildDateTime(confirm.getCreationDate().getLocalDateTime()));
        }
        if (confirm.getVgmDueDate() != null && confirm.getVgmDueDate().getLocalDateTime() != null) {
            confirmBuilder.setVgmDueDate(TransformerHelper.buildDateTime(confirm.getVgmDueDate().getLocalDateTime()));
        }
        if (confirm.getSiDueDate() != null && confirm.getSiDueDate().getLocalDateTime() != null) {
            confirmBuilder.setSiDueDate(TransformerHelper.buildDateTime(confirm.getSiDueDate().getLocalDateTime()));
        }
        if (confirm.getTransactionContact() != null) {
            setTransactionContact(confirmBuilder, confirm.getTransactionContact());
        }
        if (confirm.getGeneralComments() != null && !confirm.getGeneralComments().isEmpty() ) {
            for(String generalComment:confirm.getGeneralComments()){
                if(StringUtils.isNotBlank(generalComment)){
                    confirmBuilder.addGeneralComments(generalComment);
                }
            }
        }
        if (confirm.getCarrierCommoditySummary() != null) {
            confirmBuilder.addAllCarrierCommoditySummary(confirm.getCarrierCommoditySummary().stream().filter(Objects::nonNull).collect(Collectors.toList()));
        }
        if (confirm.getCarrierHazardousSummary() != null) {
            confirmBuilder.addAllCarrierHazardousSummary(confirm.getCarrierHazardousSummary().stream().filter(Objects::nonNull).collect(Collectors.toList()));
        }
        if (confirm.getVesselRateOfExchange() != null) {
            confirmBuilder.addAllVesselRateOfExchange(confirm.getVesselRateOfExchange().stream().filter(Objects::nonNull).collect(Collectors.toList()));
        }
        if (confirm.getCarrierTermsAndConditions() != null) {
            confirmBuilder.addAllCarrierTermsAndConditions(confirm.getCarrierTermsAndConditions().stream().filter(Objects::nonNull).collect(Collectors.toList()));
        }
        if (confirm.getCarrierReasonForChange() != null) {
            confirmBuilder.addAllCarrierReasonForChange(confirm.getCarrierReasonForChange().stream().filter(Objects::nonNull).collect(Collectors.toList()));
        }

        List<TransactionParty> parties = confirm.getParties();
        if (parties != null) {
            partyTransformer.transform(confirmBuilder, parties,notificationParties);
        }

        List<Leg> legs = confirm.getTransportLegs();
        if (legs != null) {
            carriageTransformer.transform(legs, confirmBuilder);
        }

        List<Location> locations = confirm.getTransactionLocations();
        if (locations != null) {
            locationTransformer.transform(confirmBuilder, locations);
        }
        if (confirm.getMoveType() != null) {
            confirmBuilder.setMoveType(MoveTypeMap.resolve(confirm.getMoveType()));
        }
        if (confirm.getServiceType() != null) {
            confirmBuilder.setServiceType(ServiceTypeMap.resolve(confirm.getServiceType()));
        }

        List<BCReference> references = confirm.getReferences();
        if (references != null) {
            transformReferences(confirmBuilder, references);
        }

        List<PackageDetails> packageDetails = confirm.getPackageDetails();
        if (packageDetails != null) {
            cargoTransformer.transform(confirmBuilder, packageDetails);
        }

        List<Equipment> equipments = confirm.getEquipments();
        if (equipments != null) {
            equipmentTransformer.transform(confirmBuilder, equipments);
        }

        List<BCCharge> acknowledgedCharges = confirm.getAcknowledgedCharges();
        if (acknowledgedCharges != null) {
            transformAcknowledgedCharges(confirmBuilder, acknowledgedCharges);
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

        transformSplit(confirmBuilder, confirm);

        ManifestFiler manifestFiler = confirm.getComplianceDetails();
        if (manifestFiler != null) {
            transformManifestFiler(confirmBuilder, manifestFiler);
        }

        if(bookingDetail!=null && bookingDetail.getEnrichedAttributes() !=null && bookingDetail.getEnrichedAttributes().getMultiVersionAttributes() !=null
                && bookingDetail.getEnrichedAttributes().getMultiVersionAttributes().getPartyMap() !=null) {

            BookingAdditionalMetadata.Builder metadataBuilder = BookingAdditionalMetadata.newBuilder();
            MultiVersionParties.Builder multiVersionPartiesBuilder = MultiVersionParties.newBuilder();
            Map<String, List<TransactionParty>> partyMap = bookingDetail.getEnrichedAttributes().getMultiVersionAttributes().getPartyMap();
            partyMap.forEach((role, multiVersionParties) -> {
                if (role.equals(PartyRole.Booker.name())) {
                    multiVersionPartiesBuilder.addAllBookers(multiVersionParties.stream().map(TransactionParty::getPartyINTTRACompanyId).filter(inttraCompanyId -> inttraCompanyId!=null).collect(Collectors.toList()));
                } else if (role == PartyRole.Carrier.name()) {
                    multiVersionPartiesBuilder.addAllCarriers(multiVersionParties.stream().map(TransactionParty::getPartyINTTRACompanyId).filter(inttraCompanyId -> inttraCompanyId!=null).collect(Collectors.toList()));
                } else if (role == PartyRole.Shipper.name()) {
                    multiVersionPartiesBuilder.addAllShippers(multiVersionParties.stream().map(TransactionParty::getPartyINTTRACompanyId).filter(inttraCompanyId -> inttraCompanyId!=null).collect(Collectors.toList()));
                } else if (role == PartyRole.Consignee.name()) {
                    multiVersionPartiesBuilder.addAllConsignees(multiVersionParties.stream().map(TransactionParty::getPartyINTTRACompanyId).filter(inttraCompanyId -> inttraCompanyId!=null).collect(Collectors.toList()));
                } else if (role == PartyRole.MessageRecipient.name()) {
                    multiVersionPartiesBuilder.addAllMessageRecipients(multiVersionParties.stream().map(TransactionParty::getPartyINTTRACompanyId).filter(inttraCompanyId -> inttraCompanyId!=null).collect(Collectors.toList()));
                } else if (role == PartyRole.MainNotifyParty.name()) {
                    multiVersionPartiesBuilder.addAllMainNotifyParties(multiVersionParties.stream().map(TransactionParty::getPartyINTTRACompanyId).filter(inttraCompanyId -> inttraCompanyId!=null).collect(Collectors.toList()));
                } else if (role == PartyRole.FreightPayer.name()) {
                    multiVersionPartiesBuilder.addAllFreightPayers(multiVersionParties.stream().map(TransactionParty::getPartyINTTRACompanyId).filter(inttraCompanyId -> inttraCompanyId!=null).collect(Collectors.toList()));
                } else if (role == PartyRole.BookingOffice.name()) {
                    multiVersionPartiesBuilder.addAllBookingOffices(multiVersionParties.stream().map(TransactionParty::getPartyINTTRACompanyId).filter(inttraCompanyId -> inttraCompanyId!=null).collect(Collectors.toList()));
                } else if (role == PartyRole.ContractParty.name()) {
                    multiVersionPartiesBuilder.addAllContractParties(multiVersionParties.stream().map(TransactionParty::getPartyINTTRACompanyId).filter(inttraCompanyId -> inttraCompanyId!=null).collect(Collectors.toList()));
                } else if (role == PartyRole.FirstAdditionalNotifyParty.name()) {
                    multiVersionPartiesBuilder.addAllFirstAdditionalNotifyParties(multiVersionParties.stream().map(TransactionParty::getPartyINTTRACompanyId).filter(inttraCompanyId -> inttraCompanyId!=null).collect(Collectors.toList()));
                } else if (role == PartyRole.Forwarder.name()) {
                    multiVersionPartiesBuilder.addAllForwarders(multiVersionParties.stream().map(TransactionParty::getPartyINTTRACompanyId).filter(inttraCompanyId -> inttraCompanyId!=null).collect(Collectors.toList()));
                } else if (role == PartyRole.SecondAdditionalNotifyParty.name()) {
                    multiVersionPartiesBuilder.addAllSecondAdditionalNotifyParties(multiVersionParties.stream().map(TransactionParty::getPartyINTTRACompanyId).filter(inttraCompanyId -> inttraCompanyId!=null).collect(Collectors.toList()));
                }
            });
            metadataBuilder.setMultiVersionParties(multiVersionPartiesBuilder.build());
            confirmBuilder.setBookingAdditionalMetadata(metadataBuilder.build());

        }
        confirmBuilder.setCargoRoroIndicator(confirm.isCargoRoRoIndicator());
        confirmBuilder.setCargoBreakbulkIndicator(confirm.isCargoBreakBulkIndicator());
        return confirmBuilder.build();
    }


    private void setTransactionContact(BookingConfirmationTransaction.Builder confirmBuilder,
                                       com.inttra.mercury.booking.model.Common.Artifacts.Contact contact) {
        confirmBuilder.setTransactionContact(TransformerHelper.buildContactBuilder(contact));
    }

    private void transformReferences(BookingConfirmationTransaction.Builder confirmBuilder, List<BCReference> references) {
        for (BCReference reference : references) {
            if(reference.getReferenceType() != null && reference.getReferenceValue() != null) {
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
    }

    private void transformAcknowledgedCharges(BookingConfirmationTransaction.Builder confirmBuilder,
                                              List<BCCharge> acknowledgedCharges) {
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

    private void transformManifestFiler(BookingConfirmationTransaction.Builder confirmBuilder,
                                        ManifestFiler manifestFiler) {
        BookingConfirmationTransaction.ManifestFiler.Builder builder = BookingConfirmationTransaction.ManifestFiler.newBuilder();
        if (manifestFiler.getFiler() != null)
            builder.setFiler(ManifestFilerTypeMap.resolve(manifestFiler.getFiler()));
        if (manifestFiler.getFilerID() != null)
            builder.setFilerId(manifestFiler.getFilerID());
        confirmBuilder.setComplianceDetails(builder.build());
    }

    private void transformSplit(BookingConfirmationTransaction.Builder confirmBuilder,
                                ConfirmPendingMessage confirm) {
        confirmBuilder.setSplitIndicator(confirm.isSplit());

        Split split = confirm.getSplitDetails();
        if (split != null) {
            BookingConfirmationTransaction.Split.Builder builder = BookingConfirmationTransaction.Split.newBuilder();
            if (split.getDescription() != null) {
                builder.setSplitDescription(split.getDescription());
            }
            if (split.getComments() != null) {
                builder.setSplitSpecifics(split.getComments());
            }

            if(split.getSplitReason() != null) {
                for (SplitReason splitReason : split.getSplitReason()) {
                    BookingConfirmationTransaction.SplitReason.Builder splitReasonBuilder = BookingConfirmationTransaction.SplitReason.newBuilder();
                    splitReasonBuilder.setSplitReasonType(SplitReasonTypeMap.resolve(splitReason)).build();
                    builder.addSplitReason(splitReasonBuilder.build());
                }
            }
            confirmBuilder.setSplitDetails(builder.build());
        }
    }
}