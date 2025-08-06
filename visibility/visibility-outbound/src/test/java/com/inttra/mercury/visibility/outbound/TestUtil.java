package com.inttra.mercury.visibility.outbound;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.visibility.common.model.Date;
import com.inttra.mercury.visibility.common.model.DateFormat;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventEnrichedProperties;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.model.containerEvent.EmptyIndicatorCode;
import com.inttra.mercury.visibility.common.model.containerEvent.EquipmentDetail;
import com.inttra.mercury.visibility.common.model.containerEvent.GISOutboundDetails;
import com.inttra.mercury.visibility.common.model.containerEvent.Location;
import com.inttra.mercury.visibility.common.model.containerEvent.LocationIdentifierType;
import com.inttra.mercury.visibility.common.model.containerEvent.LocationType;
import com.inttra.mercury.visibility.common.model.containerEvent.MatchedBooking;
import com.inttra.mercury.visibility.common.model.containerEvent.Reference;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.common.model.containerEvent.TransportationDate;
import com.inttra.mercury.visibility.common.model.containerEvent.TransportationDateType;
import com.inttra.mercury.visibility.common.model.containerEvent.TransportationDetail;
import com.inttra.mercury.visibility.common.model.containerEvent.TransportationLocation;
import com.inttra.mercury.visibility.common.model.containerEvent.VesselDetail;
import com.inttra.mercury.visibility.common.model.containerEvent.converters.StatusEventEnvelopeCode;
import com.inttra.mercury.visibility.common.model.containerEvent.converters.StatusEventFormat;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.StatusEventCode;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Action;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.ActionType;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.ContainerEventPreferences;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class TestUtil {

    public static String integrationProfileFormatId = "1";
    public static ActionType actionType = ActionType.EDI;
    public static Action createAction() {
        return Action.builder()
                .actionType(actionType)
                .refId(integrationProfileFormatId)
                .build();
    }

    public static String hashKey = "hashKey";
    public static Integer inttraCompanyId = 101;
    public static Subscription createSubscription() {
        return Subscription.builder()
                .activeFlag(true)
                .hashKey(hashKey)
                .inttraCompanyId(inttraCompanyId)
                .actions(Lists.newArrayList(createAction()))
                .preferences(createPreferences())
                .build();
    }

    public static Map<String, String> createPreferences() {
        return new HashMap<>() {{
            put(ContainerEventPreferences.includeSealNumbers.name(), "true");
            put(ContainerEventPreferences.isoContainerCodeToGroupCode.name(), "false");
            put(ContainerEventPreferences.sendOnlyInttraBooking.name(), "false");
            put(ContainerEventPreferences.includeTranshipmentPortsInIFTSTAAndMultipleLocationTypes.name(), "true");
            put(ContainerEventPreferences.excludedCarrierList.name(), "");
            put(ContainerEventPreferences.includeTransactionReferences.name(),
                    ReferenceType.ConsigneeReferenceNumber.name() + "," +
                    ReferenceType.CarrierBookingReference.name() + "," +
                    ReferenceType.ContractPartyReferenceNumber.name() + "," +
                    ReferenceType.ShipperReferenceNumber.name() + "," +
                    ReferenceType.BillOfLadingNumber.name() + "," +
                    ReferenceType.FreightForwarderRefNumber.name() + "," +
                    ReferenceType.PurchaseOrderNumber.name() );
        }};
    }

    public static String receiverEDIId = "ediId";
    public static StatusEventFormat ioFormat = StatusEventFormat.EDIFACT;
    public static GISOutboundDetails createGisOutboundDetails(StatusEventEnvelopeCode envelopeCode) {
        return GISOutboundDetails.builder()
                .receiverEDIId(receiverEDIId)
                .outboundFormat(ioFormat)
                .outboundEnvelopeCode(envelopeCode)
                .inboundFormat(ioFormat)
                .build();
    }

    public static String dateValue = "20210102";
    public static DateFormat dateFormat = DateFormat.CCYYMMDD;
    public static Date createDate() {
        return Date.builder()
                .dateFormat(dateFormat)
                .dateValue(dateValue)
                .build();
    }

    public static String locationIdentifier = "USNYC";
    public static String locationName = "name";
    public static LocationIdentifierType locationIdentifierType = LocationIdentifierType.UnlocOrAlias;
    public static Location createEventLocation() {
        return Location.builder()
                .identifierType(locationIdentifierType)
                .identifierValue(locationIdentifier)
                .name(locationName)
                .build();
    }

    public static String equipmentReference = "containerId";
    public static String equipmentSizeTypeCode = "isoType";
    public static EmptyIndicatorCode emptyIndicatorCode = EmptyIndicatorCode.Empty;
    public static String seal1 = "s1";
    public static String seal2 = "s2";
    public static String seal3 = "s3";
    public static Set<String> sealNumbers = Sets.newHashSet(seal1, seal2, seal3);
    public static EquipmentDetail createEquipmentDetail() {
        return EquipmentDetail.builder()
                .equipmentReference(equipmentReference)
                .equipmentSizeTypeCode(equipmentSizeTypeCode)
                .emptyIndicatorCode(emptyIndicatorCode)
                .sealNumbers(sealNumbers)
                .build();
    }

    public static String carrierRefValue = "carrierRef";
    public static ReferenceType carrierRefType = ReferenceType.CarrierBookingReference;
    public static Set<Reference> createReferences() {
        Reference carrierRef = Reference.builder()
                .referenceType(carrierRefType)
                .referenceValue(carrierRefValue)
                .build();
        return Sets.newHashSet(carrierRef);
    }

    public static String vesselName = "vessel";
    public static String imoNumber = "imo";
    public static String mmsiNumber = "callId";
    public static String vesselOperator = "scac";
    public static String vesselCountryFlag = "us";
    public static VesselDetail createVesselDetail() {
        return VesselDetail.builder()
                .vesselName(vesselName)
                .imoNumber(imoNumber)
                .mmsiNumber(mmsiNumber)
                .vesselOperator(vesselOperator)
                .vesselCountryFlag(vesselCountryFlag)
                .build();
    }

    public static TransportationDateType dateType = TransportationDateType.ActualArrivalDate;
    public static TransportationDate createTransportationDate() {
        return TransportationDate.builder()
                .dateType(dateType)
                .dateTime(createDate())
                .ignoreForOutbound(false)
                .build();
    }

    public static LocationType locationType = LocationType.PortOfLoad;
    public static String transportationLocationId = "id";
    public static TransportationLocation createTransportationLocation() {
        return TransportationLocation.builder()
                .identifierValue(locationIdentifier)
                .identifierType(locationIdentifierType)
                .locationType(locationType)
                .transportationDates(Sets.newHashSet(createTransportationDate()))
                .ignoreForOutbound(false)
                .build();
    }

    public static TransportationLocation createTransportationLocationWithDetails(String locationUNCode,
                                                                                 LocationType locationType) {
        return TransportationLocation.builder()
                .identifierValue(locationUNCode)
                .identifierType(locationIdentifierType)
                .locationType(locationType)
                .transportationDates(Sets.newHashSet(createTransportationDate()))
                .ignoreForOutbound(false)
                .build();
    }

    public static  String voyageNumber = "voy";
    public static TransportationDetail createTransportationDetail() {
        return TransportationDetail.builder()
                .vesselDetails(createVesselDetail())
                .voyageNumber(voyageNumber)
                .transportationLocations(new ArrayList<>(Collections.singletonList(createTransportationLocation())))
                .build();
    }

    public static String scac = "SCAC";
    public static String eventCode = "AA";
    public static List<String> comments = Lists.newArrayList("comment 1");
    public static Set<String> recipients = Sets.newHashSet("recipient1", "recipient2");
    public static ContainerEventSubmission createContainerEventSubmission() {
        return ContainerEventSubmission.builder()
                .carrierScac(scac)
                .eventTypeCode(eventCode)
                .eventDateTime(createDate())
                .comments(comments)
                .eventLocation(createEventLocation())
                .transportationDetails(createTransportationDetail())
                .equipmentDetails(createEquipmentDetail())
                .references(createReferences())
                .recipients(recipients)
                .build();
    }

    public static NetworkParticipant createNetworkParticipant() {
        return NetworkParticipant.builder()
                .scacCode(scac)
                .build();
    }

    public static String geoName = "New York";
    public static Geography createGeography(String locationIdValue) {
        return Geography.builder()
                .locationName(geoName)
                .unLocode(locationIdValue != null? locationIdValue : locationIdentifier)
                .build();
    }
    public static ContainerType createContainerType() {
        return ContainerType.builder()
                .typeCode(equipmentSizeTypeCode)
                .build();
    }
    public static Map<String, Geography> createTransportationLocationGeography(List<TransportationLocation> locations) {
        return locations
                .stream()
                .collect(Collectors.toMap(TransportationLocation::getId,
                        trasnportLocation -> createGeography(trasnportLocation.getIdentifierValue())));
    }

    public static Set<MatchedBooking> matchedBookings = Sets.newHashSet(MatchedBooking.builder().bookingNumber(carrierRefValue).nonInttraBooking(false).build());
    public static Set<Reference> matchedReferences = Sets.newHashSet(
            Reference.builder().referenceValue("r1").referenceType(ReferenceType.ConsigneeReferenceNumber).build(),
            Reference.builder().referenceValue("r1").referenceType(ReferenceType.INTTRAReferenceNumber).build(),
            Reference.builder().referenceValue("r1").referenceType(ReferenceType.ContractPartyReferenceNumber).build(),
            Reference.builder().referenceValue("r1").referenceType(ReferenceType.ShipperReferenceNumber).build(),
            Reference.builder().referenceValue("r1").referenceType(ReferenceType.BillOfLadingNumber).build(),
            Reference.builder().referenceValue("r1").referenceType(ReferenceType.FreightForwarderRefNumber).build(),
            Reference.builder().referenceValue("r1").referenceType(ReferenceType.PurchaseOrderNumber).build(),
            Reference.builder().referenceValue("r1").referenceType(ReferenceType.ShipmentID).build()
            );
    public static Set<Subscription> subscriptions = Sets.newHashSet(createSubscription());

    public static ContainerEventEnrichedProperties createContainerEventEnrichedProperties(ContainerEventSubmission containerEventSubmission) {
        Map<String, Geography> resolvedLocations = createTransportationLocationGeography(containerEventSubmission.getTransportationDetails().getTransportationLocations());
        return ContainerEventEnrichedProperties.builder()
                .statusEventCode(StatusEventCode.builder().eventCode("AE").active(true).build())
                .carrierNetworkParticipant(createNetworkParticipant())
                .eventLocationGeography(createGeography(null))
                .isoContainerType(createContainerType())
                .transportationLocationGeography(resolvedLocations)
                .matchedBookings(matchedBookings)
                .matchedShippingInstructions(null)
                .matchedBillOfLadings(null)
                .recipientCompanyIds(null)
                .matchedReferences(matchedReferences)
                .subscriptions(subscriptions)
                .build();
    }

    public static OffsetDateTime createOffsetDateTime() {
        return LocalDate.of(2021,1,1).atStartOfDay(ZoneId.systemDefault()).toInstant().atOffset(ZoneOffset.UTC);
    }

    public static java.util.Date createJavaDate() {
        return java.util.Date.from(LocalDate.of(2021,1,1).atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    public static ContainerEventOutbound createContainerEventOutbound(StatusEventEnvelopeCode... envelope) {
        return ContainerEventOutbound.builder()
                .integrationProfileFormatId(integrationProfileFormatId)
                .sequenceNumber(String.valueOf(createJavaDate().getTime()))
                .subscription(createSubscription())
                .expiresOn(createJavaDate())
                .inboundContainerEventId(hashKey)
                .gisOutboundDetails(createGisOutboundDetails(envelope != null && envelope.length > 0 ? envelope[0]: null))
                .build();
    }

    public static ContainerEvent createContainerEvent() {
        ContainerEventSubmission containerEventSubmission = createContainerEventSubmission();
        ContainerEventEnrichedProperties containerEventEnrichedProperties = createContainerEventEnrichedProperties(containerEventSubmission);
        return ContainerEvent.builder()
                .hashKey(hashKey)
                .containerEventSubmission(containerEventSubmission)
                .enrichedProperties(containerEventEnrichedProperties)
                .expiresOn(createJavaDate())
                .lastModifiedDateUtc(createOffsetDateTime())
                .build();
    }

    public static ContainerEvent loadEvent() {
        try(InputStream inputStream = Objects.requireNonNull(TestUtil.class.getClassLoader().getResourceAsStream("awsContainerEventModel/containerEvent.json"))) {
            return Json.fromJsonString(new String(inputStream.readAllBytes()), ContainerEvent.class);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load container event from JSON", e);
        }
    }
}
