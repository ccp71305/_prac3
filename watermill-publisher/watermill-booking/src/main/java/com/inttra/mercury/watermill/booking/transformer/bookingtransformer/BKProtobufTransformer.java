package com.inttra.mercury.watermill.booking.transformer.bookingtransformer;

import com.e2open.watermill.proto.logistics.Booking;
import com.e2open.watermill.proto.logistics.BookingAdditionalMetadata;
import com.e2open.watermill.proto.logistics.BookingChangeEvent;
import com.e2open.watermill.proto.logistics.BookingTransaction;
import com.e2open.watermill.proto.logistics.ExternalPartyIdentifiers;
import com.e2open.watermill.proto.logistics.MultiVersionParties;
import com.e2open.watermill.proto.logistics.SubscriptionType;
import com.google.inject.Inject;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCCharge;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.Split;
import com.inttra.mercury.booking.inbound.confirmation.types.BCPendingReasonType;
import com.inttra.mercury.booking.inbound.confirmation.types.SplitReason;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.ManifestFiler;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.watermill.booking.model.WatermillBookingDetail;
import com.inttra.mercury.watermill.booking.transformer.TransformerHelper;
import com.inttra.mercury.watermill.booking.type.BCReferenceTypeMap;
import com.inttra.mercury.watermill.booking.type.BRReferenceTypeMap;
import com.inttra.mercury.watermill.booking.type.BookingResponseTypeMap;
import com.inttra.mercury.watermill.booking.type.BookingStateMap;
import com.inttra.mercury.watermill.booking.type.ChannelTypeMap;
import com.inttra.mercury.watermill.booking.type.ChargeTypeMap;
import com.inttra.mercury.watermill.booking.type.ManifestFilerTypeMap;
import com.inttra.mercury.watermill.booking.type.MoveTypeMap;
import com.inttra.mercury.watermill.booking.type.PendingReasonTypeMap;
import com.inttra.mercury.watermill.booking.type.ServiceTypeMap;
import com.inttra.mercury.watermill.booking.type.SplitReasonTypeMap;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
public class BKProtobufTransformer {

    private final BKCargoTransformer cargoTransformer;
    private final BKEquipmentTransformer equipmentTransformer;
    private final BKLocationTransformer locationTransformer;
    private final BKCarriageTransformer carriageTransformer;
    private final BKPartyTransformer partyTransformer;

    @Inject
    public BKProtobufTransformer(BKCargoTransformer cargoTransformer, BKEquipmentTransformer equipmentTransformer,
                                 BKLocationTransformer locationTransformer, BKCarriageTransformer carriageTransformer,
                                 BKPartyTransformer partyTransformer) {
        this.cargoTransformer = cargoTransformer;
        this.equipmentTransformer = equipmentTransformer;
        this.locationTransformer = locationTransformer;
        this.carriageTransformer = carriageTransformer;
        this.partyTransformer = partyTransformer;
    }

    public BookingChangeEvent transform(WatermillBookingDetail bookingDetail, List<TransactionParty> notificationParties, Map<String, Set<String>> externalIdentifiers) {
        String payloadId = UUID.randomUUID().toString();
        BookingTransaction bookingTransaction = buildBookingTransaction(bookingDetail,notificationParties,externalIdentifiers);
       String primaryKey = buildPrimaryKey(bookingDetail);
        Booking.Builder bookingBuilder = Booking.newBuilder()
                .setTransaction(bookingTransaction)
                .setVersion(payloadId);
        bookingBuilder = bookingBuilder.setPrimaryKey(primaryKey);
        Booking booking = bookingBuilder.build();
        return BookingChangeEvent.newBuilder()
                .setMessageId(payloadId)
                .addUpserts(booking).build();
    }

    private BookingTransaction buildBookingTransaction(WatermillBookingDetail bookingDetail, List<TransactionParty> notificationParties, Map<String, Set<String>> externalIdentifiers) {
        BookingTransaction.Builder bookingTransactionBuilder = BookingTransaction.newBuilder()
                .setBookingState(BookingStateMap.resolve(bookingDetail.getState()))
                .setInttraReferenceNumber(bookingDetail.getPayload().getInttraReference());
        if(bookingDetail.getState().isCarrierStatus()){
            ConfirmPendingMessage confirm = (ConfirmPendingMessage) bookingDetail.getPayload();
            buildBookingConfirmTransaction(confirm,bookingTransactionBuilder,notificationParties,bookingDetail.getEnrichedAttributes(),externalIdentifiers);
        }else{
            BookingRequestContract bookingRequest= (BookingRequestContract) bookingDetail.getPayload();
            buildBookingRequestTransaction(bookingRequest,bookingTransactionBuilder,notificationParties,bookingDetail.getEnrichedAttributes(),externalIdentifiers);
        }


        return bookingTransactionBuilder.build();
    }

    private void buildBookingRequestTransaction(BookingRequestContract bookingRequest, BookingTransaction.Builder bookingTransactionBuilder,List<TransactionParty> notificationParties,EnrichedAttributes enrichedAttributes, Map<String, Set<String>> externalIdentifiers) {


        if (bookingRequest.getSenderID() != null) {
            bookingTransactionBuilder.setSenderId(bookingRequest.getSenderID());
        }
        if (bookingRequest.getPayloadID() != null) {
            bookingTransactionBuilder.setPayloadId(bookingRequest.getPayloadID());
        }
        if (bookingRequest.getShipmentId() != null) {
            bookingTransactionBuilder.setShipmentId(bookingRequest.getShipmentId());
        }
        if (bookingRequest.getCargoHazardousIndicator() != null) {
            bookingTransactionBuilder.setCargoHazardousIndicator(bookingRequest.getCargoHazardousIndicator());
        }
        if (bookingRequest.getCargoEnvironmentalPollutantIndicator() != null) {
            bookingTransactionBuilder.setCargoEnvironmentalPollutantIndicator(bookingRequest.getCargoEnvironmentalPollutantIndicator());
        }
        if (bookingRequest.getCargoOutofGaugeIndicator() != null) {
            bookingTransactionBuilder.setCargoOutOfGaugeIndicator(bookingRequest.getCargoOutofGaugeIndicator());
        }
        if (bookingRequest.getCargoControlledEnvironmentIndicator() != null) {
            bookingTransactionBuilder.setCargoControlledEnvironmentIndicator(bookingRequest.getCargoControlledEnvironmentIndicator());
        }
        if (bookingRequest.getCustomerChangeSummary() != null) {
            for(String customerChangeSummary: bookingRequest.getCustomerChangeSummary()){
                if(StringUtils.isNotBlank(customerChangeSummary)){
                    bookingTransactionBuilder.addCustomerChangeSummaries(customerChangeSummary);

                }
            }
        }

        if (bookingRequest.getCarrierReferenceNumber() != null) {
            bookingTransactionBuilder.setCarrierReferenceNumber(bookingRequest.getCarrierReferenceNumber());
        }
        if (bookingRequest.getMessageDate() != null && bookingRequest.getMessageDate().getLocalDateTime() != null) {
            bookingTransactionBuilder.setMessageDate(TransformerHelper.buildDateTime(bookingRequest.getMessageDate().getLocalDateTime()));
        }
        if (bookingRequest.getCreationDate() != null && bookingRequest.getCreationDate().getLocalDateTime() != null) {
            bookingTransactionBuilder.setCreationDate(TransformerHelper.buildDateTime(bookingRequest.getCreationDate().getLocalDateTime()));
        }

        if (bookingRequest.getTransactionContact() != null) {
            setTransactionContact(bookingTransactionBuilder, bookingRequest.getTransactionContact());
        }
        if (bookingRequest.getGeneralComments() != null && !bookingRequest.getGeneralComments().isEmpty() ) {
            for(String generalComment:bookingRequest.getGeneralComments()){
                if(StringUtils.isNotBlank(generalComment)){
                    bookingTransactionBuilder.addGeneralComments(generalComment);
                }
            }
        }

        if (bookingRequest.getNumberOfSeaWayBills() != null && StringUtils.isNotBlank(bookingRequest.getNumberOfSeaWayBills())) {
            bookingTransactionBuilder.setNumberOfSeawayBills(bookingRequest.getNumberOfSeaWayBills());
        }
        List<TransactionParty> parties = bookingRequest.getParties();
        if (parties != null) {
            partyTransformer.transform(bookingTransactionBuilder, parties, notificationParties);
        }

        List<Leg> legs = bookingRequest.getTransportLegs();
        if (legs != null) {
            carriageTransformer.transform(legs, bookingTransactionBuilder);
        }

        List<Location> locations = bookingRequest.getTransactionLocations();
        if (locations != null) {
            locationTransformer.transform(bookingTransactionBuilder, locations);
        }
        if (bookingRequest.getMoveType() != null) {
            bookingTransactionBuilder.setMoveType(MoveTypeMap.resolve(bookingRequest.getMoveType()));
        }
        if (bookingRequest.getServiceType() != null) {
            bookingTransactionBuilder.setServiceType(ServiceTypeMap.resolve(bookingRequest.getServiceType()));
        }

        List<BRReference> references = bookingRequest.getReferences();
        if (references != null) {
            transformBRReferences(bookingTransactionBuilder, references);
        }

        List<PackageDetails> packageDetails = bookingRequest.getPackageDetails();
        if (packageDetails != null) {
            cargoTransformer.transform(bookingTransactionBuilder, packageDetails);
        }

        List<Equipment> equipments = bookingRequest.getEquipments();
        if (equipments != null) {
            equipmentTransformer.transform(bookingTransactionBuilder, equipments);
        }


        if (bookingRequest.getChannel() != null) {
            bookingTransactionBuilder.setChannel(ChannelTypeMap.resolve(bookingRequest.getChannel()));
        }


        ManifestFiler manifestFiler = bookingRequest.getComplianceDetails();
        if (manifestFiler != null) {
            transformManifestFiler(bookingTransactionBuilder, manifestFiler);
        }

        BookingAdditionalMetadata bookingAdditionalMetadata= transformMultiVersionParties(enrichedAttributes);
        bookingTransactionBuilder.setBookingAdditionalMetadata(bookingAdditionalMetadata);

        transformExternalIdentifiers(bookingTransactionBuilder, externalIdentifiers);

        bookingTransactionBuilder.setCargoBreakbulkIndicator(bookingRequest.isCargoBreakBulkIndicator());
        bookingTransactionBuilder.setCargoRoroIndicator(bookingRequest.isCargoRoRoIndicator());

    }

    private static BookingAdditionalMetadata transformMultiVersionParties(EnrichedAttributes enrichedAttributes) {
        if(enrichedAttributes !=null && enrichedAttributes.getMultiVersionAttributes() !=null && enrichedAttributes.getMultiVersionAttributes().getPartyMap() !=null){


            BookingAdditionalMetadata.Builder metadataBuilder =BookingAdditionalMetadata.newBuilder();
            MultiVersionParties.Builder multiVersionPartiesBuilder = MultiVersionParties.newBuilder();
            Map<String, List<TransactionParty>> partyMap= enrichedAttributes.getMultiVersionAttributes().getPartyMap();
            partyMap.forEach((role,multiVersionParties) -> {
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
                }else if (role == PartyRole.CustomsBroker.name()) {
                    multiVersionPartiesBuilder.addAllCustomsBrokers(multiVersionParties.stream().map(TransactionParty::getPartyINTTRACompanyId).filter(inttraCompanyId -> inttraCompanyId!=null).collect(Collectors.toList()));
                }
            });
            metadataBuilder.setMultiVersionParties(multiVersionPartiesBuilder.build());
            return metadataBuilder.build();


        }
        return null;
    }


    private String buildPrimaryKey(WatermillBookingDetail bookingDetail) {
        return bookingDetail.getPayload().getInttraReference();
    }

    public void buildBookingConfirmTransaction(ConfirmPendingMessage confirm, BookingTransaction.Builder bookingTransactionBuilder, List<TransactionParty> notificationParties, EnrichedAttributes enrichedAttributes,Map<String, Set<String>> externalIdentifiers) {

        if (confirm.getSenderID() != null) {
            bookingTransactionBuilder.setSenderId(confirm.getSenderID());
        }
        if (confirm.getPayloadID() != null) {
            bookingTransactionBuilder.setPayloadId(confirm.getPayloadID());
        }
        if (confirm.getShipmentId() != null) {
            bookingTransactionBuilder.setShipmentId(confirm.getShipmentId());
        }
        if (confirm.getCargoHazardousIndicator() != null) {
            bookingTransactionBuilder.setCargoHazardousIndicator(confirm.getCargoHazardousIndicator());
        }
        if (confirm.getCargoEnvironmentalPollutantIndicator() != null) {
            bookingTransactionBuilder.setCargoEnvironmentalPollutantIndicator(confirm.getCargoEnvironmentalPollutantIndicator());
        }
        if (confirm.getCargoOutofGaugeIndicator() != null) {
            bookingTransactionBuilder.setCargoOutOfGaugeIndicator(confirm.getCargoOutofGaugeIndicator());
        }
        if (confirm.getCargoControlledEnvironmentIndicator() != null) {
            bookingTransactionBuilder.setCargoControlledEnvironmentIndicator(confirm.getCargoControlledEnvironmentIndicator());
        }

        if (confirm.getBookingResponseType() != null) {
            bookingTransactionBuilder.setBookingResponseType(BookingResponseTypeMap.resolve(confirm.getBookingResponseType()));
        }
        if (confirm.getCarrierReferenceNumber() != null) {
            bookingTransactionBuilder.setCarrierReferenceNumber(confirm.getCarrierReferenceNumber());
        }
        if (confirm.getMessageDate() != null && confirm.getMessageDate().getLocalDateTime() != null) {
            bookingTransactionBuilder.setMessageDate(TransformerHelper.buildDateTime(confirm.getMessageDate().getLocalDateTime()));
        }
        if (confirm.getCreationDate() != null && confirm.getCreationDate().getLocalDateTime() != null) {
            bookingTransactionBuilder.setCreationDate(TransformerHelper.buildDateTime(confirm.getCreationDate().getLocalDateTime()));
        }
        if (confirm.getVgmDueDate() != null && confirm.getVgmDueDate().getLocalDateTime() != null) {
            bookingTransactionBuilder.setVgmDueDate(TransformerHelper.buildDateTime(confirm.getVgmDueDate().getLocalDateTime()));
        }
        if (confirm.getSiDueDate() != null && confirm.getSiDueDate().getLocalDateTime() != null) {
            bookingTransactionBuilder.setSiDueDate(TransformerHelper.buildDateTime(confirm.getSiDueDate().getLocalDateTime()));
        }
        if (confirm.getTransactionContact() != null) {
            setTransactionContact(bookingTransactionBuilder, confirm.getTransactionContact());
        }
        if (confirm.getGeneralComments() != null) {
            bookingTransactionBuilder.addAllGeneralComments(confirm.getGeneralComments().stream().filter(Objects::nonNull).collect(Collectors.toList()));
        }
        if (confirm.getCarrierCommoditySummary() != null) {
            bookingTransactionBuilder.addAllCarrierCommoditySummary(confirm.getCarrierCommoditySummary().stream().filter(Objects::nonNull).collect(Collectors.toList()));
        }
        if (confirm.getCarrierHazardousSummary() != null) {
            bookingTransactionBuilder.addAllCarrierHazardousSummary(confirm.getCarrierHazardousSummary().stream().filter(Objects::nonNull).collect(Collectors.toList()));
        }
        if (confirm.getVesselRateOfExchange() != null) {
            bookingTransactionBuilder.addAllVesselRateOfExchange(confirm.getVesselRateOfExchange().stream().filter(Objects::nonNull).collect(Collectors.toList()));
        }
        if (confirm.getCarrierTermsAndConditions() != null) {
            bookingTransactionBuilder.addAllCarrierTermsAndConditions(confirm.getCarrierTermsAndConditions().stream().filter(Objects::nonNull).collect(Collectors.toList()));
        }
        if (confirm.getCarrierReasonForChange() != null) {
            bookingTransactionBuilder.addAllCarrierReasonForChange(confirm.getCarrierReasonForChange().stream().filter(Objects::nonNull).collect(Collectors.toList()));
        }

        List<TransactionParty> parties = confirm.getParties();
        if (parties != null) {
            partyTransformer.transform(bookingTransactionBuilder, parties,notificationParties);
        }

        List<Leg> legs = confirm.getTransportLegs();
        if (legs != null) {
            carriageTransformer.transform(legs, bookingTransactionBuilder);
        }

        List<Location> locations = confirm.getTransactionLocations();
        if (locations != null) {
            locationTransformer.transform(bookingTransactionBuilder, locations);
        }
        if (confirm.getMoveType() != null) {
            bookingTransactionBuilder.setMoveType(MoveTypeMap.resolve(confirm.getMoveType()));
        }
        if (confirm.getServiceType() != null) {
            bookingTransactionBuilder.setServiceType(ServiceTypeMap.resolve(confirm.getServiceType()));
        }

        List<BCReference> references = confirm.getReferences();
        if (references != null) {
            transformBCReferences(bookingTransactionBuilder, references);
        }

        List<PackageDetails> packageDetails = confirm.getPackageDetails();
        if (packageDetails != null) {
            cargoTransformer.transform(bookingTransactionBuilder, packageDetails);
        }

        List<Equipment> equipments = confirm.getEquipments();
        if (equipments != null) {
            equipmentTransformer.transform(bookingTransactionBuilder, equipments);
        }

        List<BCCharge> acknowledgedCharges = confirm.getAcknowledgedCharges();
        if (acknowledgedCharges != null) {
            transformAcknowledgedCharges(bookingTransactionBuilder, acknowledgedCharges);
        }

        if (confirm.getPendingReason() != null) {
            for (BCPendingReasonType pendingReasonType : confirm.getPendingReason()) {
                bookingTransactionBuilder.addPendingReason(PendingReasonTypeMap.resolve(pendingReasonType));
            }
        }

        if (confirm.getPendingDescription() != null) {
            bookingTransactionBuilder.setPendingDescription(confirm.getPendingDescription());
        }

        if (confirm.getChannel() != null) {
            bookingTransactionBuilder.setChannel(ChannelTypeMap.resolve(confirm.getChannel()));
        }

        transformSplit(bookingTransactionBuilder, confirm);

        ManifestFiler manifestFiler = confirm.getComplianceDetails();
        if (manifestFiler != null) {
            transformManifestFiler(bookingTransactionBuilder, manifestFiler);
        }

        BookingAdditionalMetadata bookingAdditionalMetadata= transformMultiVersionParties(enrichedAttributes);
        bookingTransactionBuilder.setBookingAdditionalMetadata(bookingAdditionalMetadata);

        transformExternalIdentifiers(bookingTransactionBuilder, externalIdentifiers);

        bookingTransactionBuilder.setCargoRoroIndicator(confirm.isCargoRoRoIndicator());
        bookingTransactionBuilder.setCargoBreakbulkIndicator(confirm.isCargoBreakBulkIndicator());
    }

    private void transformExternalIdentifiers(BookingTransaction.Builder bookingTransactionBuilder, Map<String, Set<String>> externalIdentifiers) {
        if(externalIdentifiers !=null){
            externalIdentifiers.forEach((duns, maps) ->{
                ExternalPartyIdentifiers  externalPartyIdentifiers = ExternalPartyIdentifiers.newBuilder().
                        setDuns(duns).
                        setSubscriptionType(SubscriptionType.SUBSCRIPTION_TYPE_E2NET).addAllMaps(maps).build();
                bookingTransactionBuilder.addExternalPartyIdentifiers(externalPartyIdentifiers);
            });
        }
    }


    private void setTransactionContact(BookingTransaction.Builder confirmBuilder,
                                       com.inttra.mercury.booking.model.Common.Artifacts.Contact contact) {
        confirmBuilder.setTransactionContact(TransformerHelper.buildContactBuilder(contact));
    }

    private void transformBRReferences(BookingTransaction.Builder confirmBuilder, List<BRReference> references) {
        for (BRReference reference : references) {
            if(reference.getReferenceType() != null && reference.getReferenceValue() != null) {
                BookingTransaction.Reference.Builder refBuilder = BookingTransaction.Reference.newBuilder()
                        .setReferenceType(BRReferenceTypeMap.resolve(reference.getReferenceType()))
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


    private void transformBCReferences(BookingTransaction.Builder confirmBuilder, List<BCReference> references) {
        for (BCReference reference : references) {
            if(reference.getReferenceType() != null && reference.getReferenceValue() != null) {
                BookingTransaction.Reference.Builder refBuilder = BookingTransaction.Reference.newBuilder()
                        .setReferenceType(BCReferenceTypeMap.resolve(reference.getReferenceType()))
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

    private void transformAcknowledgedCharges(BookingTransaction.Builder confirmBuilder,
                                              List<BCCharge> acknowledgedCharges) {
        for (BCCharge charge : acknowledgedCharges) {
            BookingTransaction.AcknowledgedCharge.Builder acknowledgedChargeBuilder =
                    BookingTransaction.AcknowledgedCharge.newBuilder();
            if (charge.getChargeType() != null) {
                acknowledgedChargeBuilder.setChargeType(ChargeTypeMap.resolve(charge.getChargeType()));
            }
            if (charge.getChargeNote() != null) {
                acknowledgedChargeBuilder.setChargeNote(charge.getChargeNote());
            }
            confirmBuilder.addAcknowledgedCharges(acknowledgedChargeBuilder.build());
        }
    }

    private void transformManifestFiler(BookingTransaction.Builder confirmBuilder,
                                        ManifestFiler manifestFiler) {
        BookingTransaction.ManifestFiler.Builder builder = BookingTransaction.ManifestFiler.newBuilder();
        if (manifestFiler.getFiler() != null)
            builder.setFiler(ManifestFilerTypeMap.resolve(manifestFiler.getFiler()));
        if (manifestFiler.getFilerID() != null)
            builder.setFilerId(manifestFiler.getFilerID());
        confirmBuilder.setComplianceDetails(builder.build());
    }

    private void transformSplit(BookingTransaction.Builder confirmBuilder,
                                ConfirmPendingMessage confirm) {
        confirmBuilder.setSplitIndicator(confirm.isSplit());

        Split split = confirm.getSplitDetails();
        if (split != null) {
            BookingTransaction.Split.Builder builder = BookingTransaction.Split.newBuilder();
            if (split.getDescription() != null) {
                builder.setSplitDescription(split.getDescription());
            }
            if (split.getComments() != null) {
                builder.setSplitSpecifics(split.getComments());
            }

            if(split.getSplitReason() != null) {
                for (SplitReason splitReason : split.getSplitReason()) {
                    BookingTransaction.SplitReason.Builder splitReasonBuilder = BookingTransaction.SplitReason.newBuilder();
                    splitReasonBuilder.setSplitReasonType(SplitReasonTypeMap.resolve(splitReason)).build();
                    builder.addSplitReason(splitReasonBuilder.build());
                }
            }
            confirmBuilder.setSplitDetails(builder.build());
        }
    }
}