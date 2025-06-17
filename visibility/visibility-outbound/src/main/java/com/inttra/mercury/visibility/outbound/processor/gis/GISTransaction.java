package com.inttra.mercury.visibility.outbound.processor.gis;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.visibility.common.model.DateFormat;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.EmptyIndicatorCode;
import com.inttra.mercury.visibility.common.model.containerEvent.EquipmentDetail;
import com.inttra.mercury.visibility.common.model.containerEvent.Location;
import com.inttra.mercury.visibility.common.model.containerEvent.LocationType;
import com.inttra.mercury.visibility.common.model.containerEvent.Reference;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.common.model.containerEvent.TransportationDate;
import com.inttra.mercury.visibility.common.model.containerEvent.TransportationDateType;
import com.inttra.mercury.visibility.common.model.containerEvent.TransportationDetail;
import com.inttra.mercury.visibility.common.model.containerEvent.TransportationLocation;
import com.inttra.mercury.visibility.common.model.containerEvent.VesselDetail;
import com.inttra.mercury.visibility.common.model.containerEvent.converters.StatusEventEnvelopeCode;
import com.inttra.mercury.visibility.common.model.containerEvent.converters.StatusEventFormat;
import com.inttra.mercury.visibility.common.networkservices.geography.GeographyResolutionService;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import com.inttra.mercury.visibility.common.networkservices.participant.ParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.Alias;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.ContainerEventPreferences;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Singleton
@Slf4j
public class GISTransaction {
    private static final String LATITUDE_REF_QUALIFIER = "LL";
    private static final String LONGITUDE_REF_QUALIFIER = "LH";
    private static final String SEAL_NUMBER_REF_QUALIFIER = "SN";

    private static final Map<ReferenceType, String> GIS_REFERENCE_QUALIFIER = Map.of(
            ReferenceType.CarrierBookingReference, "BN",
            ReferenceType.BillOfLadingNumber, "BM",
            ReferenceType.PurchaseOrderNumber, "PO",
            ReferenceType.ShipperReferenceNumber, "SI",
            ReferenceType.FreightForwarderRefNumber, "FN",
            ReferenceType.ConsigneeReferenceNumber, "ANT",
            ReferenceType.ContractPartyReferenceNumber, "AGB"
    );

    private static final Map<LocationType, String> GIS_LOCATION_QUALIFIER = Map.of(
            LocationType.PortOfLoad, "9",
            LocationType.PlaceOfReceipt, "88",
            LocationType.PortOfDischarge, "11",
            LocationType.PlaceOfDelivery, "7",
            LocationType.TransshipmentLocation, "13"
    );

    private static final Map<TransportationDateType, String> GIS_LOCATION_DATE_QUALIFIER = Map.of(
            TransportationDateType.EstimatedArrivalDate, "132",
            TransportationDateType.ActualArrivalDate, "178",
            TransportationDateType.EstimatedDepartureDate, "133",
            TransportationDateType.ActualDepartureDate, "186"
    );

    public static final Set<ReferenceType> SINGLE_REFERENCE_TYPES =
            new HashSet<>(Arrays.asList(ReferenceType.CarrierBookingReference,
                    ReferenceType.ContractPartyReferenceNumber, ReferenceType.ConsigneeReferenceNumber,
                    ReferenceType.ShipperReferenceNumber, ReferenceType.FreightForwarderRefNumber));

    public static final Set<ReferenceType> REFERENCE_TYPE_ORDER = new LinkedHashSet<>(SINGLE_REFERENCE_TYPES);
    static {
        REFERENCE_TYPE_ORDER.add(ReferenceType.BillOfLadingNumber);
        REFERENCE_TYPE_ORDER.add(ReferenceType.PurchaseOrderNumber);
    }

    private final ParticipantService participantService;
    private final GeographyResolutionService geographyResolutionService;

    @Inject
    public GISTransaction(ParticipantService participantService,
                          GeographyResolutionService geographyResolutionService) {
        this.participantService = participantService;
        this.geographyResolutionService = geographyResolutionService;
    }

    public String build(ContainerEventOutbound containerEventOutbound, ContainerEvent containerEventInbound) {
        return buildTransaction(containerEventOutbound, containerEventInbound);
    }

    private String buildTransaction(ContainerEventOutbound containerEventOutbound, ContainerEvent containerEventInbound) {
        StringBuilder sb = new StringBuilder();
        addLine(buildHDR315(containerEventOutbound, containerEventInbound), sb);
        addLine(buildHSTATUSR315(containerEventOutbound, containerEventInbound), sb);
        addLine(buildHDATETIM315(containerEventOutbound, containerEventInbound), sb);
        addLine(buildHNAMECC315(containerEventOutbound, containerEventInbound), sb);
        addLine(buildDCONSIGN315(containerEventOutbound, containerEventInbound), sb);
        addLine(buildDSTATUS315(containerEventOutbound, containerEventInbound), sb);
        addLine(buildDSTSREF315(containerEventOutbound, containerEventInbound), sb);
        addLine(buildDSTSDT315(containerEventOutbound, containerEventInbound), sb);
        addLine(buildDSTSTXT315(containerEventOutbound, containerEventInbound), sb);
        addLine(buildDSTSLOC315(containerEventOutbound, containerEventInbound), sb);
        addLine(buildDTRANSMV315(containerEventOutbound, containerEventInbound), sb);
        addLine(buildDTRANLOC315(containerEventOutbound, containerEventInbound), sb);
        addLine(buildDEQUIPM315(containerEventOutbound, containerEventInbound), sb);
        addLine(buildDEQUIP2315(containerEventOutbound, containerEventInbound), sb);
        return sb.toString();
    }

    private void addLine(String line, StringBuilder sb) {
        if (!StringUtils.isBlank(line)) {
            sb.append(line).append("\n");
        }
    }

    private String buildHDR315(ContainerEventOutbound containerEventOutbound, ContainerEvent containerEventInbound) {
/* GIS Elements
      - name: HDR_Sender -> 'iNTTRA' (not sure why lower case 'i'. Legacy code is using it so porting as is)
      - name: HDR_Receiver -> EDI ID of customer/IPF
      - name: HDR_Transaction -> Outbound format IFTSTA or 315
      - name: HDR_Version -> 'Version'
      - name: HDR_Testindicator -> 'T'
 */
        //TODO: If hard coded values do not work, then need to get values from inbound
        //
        return String.format(GISFileSegmentFormat.HDR315.getStringFormat()
                , GISFileSegmentFormat.HDR315.name()
                , "iNTTRA"
                , containerEventOutbound.getGisOutboundDetails().getReceiverEDIId()
                , containerEventOutbound.getGisOutboundDetails().getOutboundFormat().getFormat()
                , "Version"
                , "T"
        );
    }

    private String buildHSTATUSR315(ContainerEventOutbound containerEventOutbound, ContainerEvent containerEventInbound) {
/* GIS Elements
          - name: HSTATUSR315_EDISen -> Inbound EDI ID -> Default to INTTRA
          - name: HSTATUSR315_EDISenQua -> "ZZ"
          - name: HSTATUSR315_EDIRec -> EDI ID of customer/IPF
          - name: HSTATUSR315_EDIRecQua -> "ZZ"
          - name: HSTATUSR315_MsgID -> Inbound format IFTSTA or 315
          - name: HSTATUSR315_MsgNum -> Inbound Message Number
          - name: HSTATUSR315_MsgFunCde -> Inbound Message Function Code (UN for IFTSTA QO for 315
*/
        return String.format(GISFileSegmentFormat.HSTATUSR315.getStringFormat()
                , GISFileSegmentFormat.HSTATUSR315.name()
                , "INTTRA"
                , "ZZ"
                , containerEventOutbound.getGisOutboundDetails().getReceiverEDIId()
                , "ZZ"
                , containerEventOutbound.getGisOutboundDetails().getInboundFormat().getFormat()
                , containerEventInbound.getHashKey()
                , (StatusEventFormat.ANSI == containerEventOutbound.getGisOutboundDetails().getInboundFormat()) ? "QO" : "UN"
        );
    }

    private String buildHDATETIM315(ContainerEventOutbound containerEventOutbound, ContainerEvent containerEventInbound) {
/* GIS Elements
          - name: HDATETIM315_DateQua -> 137
          - name: HDATETIM315_Date - YYYYMMDDHHmmSSGMT
          - name: HDATETIM315_DateFormat -> 303
*/
        String messageDateTime = DateFormat.CCYYMMDDHHMMSS.toString(LocalDateTime.now(Clock.systemUTC())) + "GMT";
        return String.format(GISFileSegmentFormat.HDATETIM315.getStringFormat()
                , GISFileSegmentFormat.HDATETIM315.name()
                , "137"
                , messageDateTime
                , "303"
        );
    }

    private String buildHNAMECC315(ContainerEventOutbound containerEventOutbound, ContainerEvent containerEventInbound) {
/* GIS Elements
          - name: HNAMECC315_PartyQua
          - name: HNAMECC315_PartyID
          - name: HNAMECC315_CodeQua
          - name: HNAMECC315_CodeAge
          - name: HNAMECC315_Add1
          - name: HNAMECC315_Add2
          - name: HNAMECC315_Add3
          - name: HNAMECC315_Add4
          - name: HNAMECC315_Add5
          - name: HNAMECC315_Name1
          - name: HNAMECC315_Name2
          - name: HNAMECC315_Name3
          - name: HNAMECC315_Name4
          - name: HNAMECC315_Name5
          - name: HNAMECC315_Nopobox1
          - name: HNAMECC315_Nopobox2
          - name: HNAMECC315_Nopobox3
          - name: HNAMECC315_Nopobox4
          - name: HNAMECC315_City
          - name: HNAMECC315_CityCde
          - name: HNAMECC315_Contact
*/
        return String.format(GISFileSegmentFormat.HNAMECC315.getStringFormat()
                , GISFileSegmentFormat.HNAMECC315.name()
                , "CA"
                , getScacCode(containerEventOutbound, containerEventInbound)
                , "160"
                , "87"
                , "EMPTY"
                , ""
                , ""
                , ""
                , ""
                , ""
                , ""
                , ""
                , ""
                , ""
                , ""
                , ""
                , ""
                , ""
                , ""
                , ""
                , ""
        );
    }

    private String buildDCONSIGN315(ContainerEventOutbound containerEventOutbound, ContainerEvent containerEventInbound) {
/* GIS Elements
          - name: DCONSIGN315_ConItmNum
*/
        return String.format(GISFileSegmentFormat.DCONSIGN315.getStringFormat()
                , GISFileSegmentFormat.DCONSIGN315.name()
                , "1"
        );
    }

    private String buildDSTATUS315(ContainerEventOutbound containerEventOutbound, ContainerEvent containerEventInbound) {
/* GIS Elements
          - name: DSTATUS315_StatusCde
*/
        return String.format(GISFileSegmentFormat.DSTATUS315.getStringFormat()
                , GISFileSegmentFormat.DSTATUS315.name()
                , containerEventInbound.getContainerEventSubmission().getEventTypeCode()
        );
    }

    private String buildDSTSREF315(ContainerEventOutbound containerEventOutbound, ContainerEvent containerEventInbound) {
/* GIS Elements
          - name: DSTATUSREF_RefQua
          - name: DSTATUSREF_RefNum
*/
        StringBuilder sb = new StringBuilder();
        int maxRefCount = (StatusEventFormat.ANSI == containerEventOutbound.getGisOutboundDetails().getOutboundFormat()) ? 29 : 30;
        maxRefCount = addVesselCoordinatesReferences(containerEventInbound, sb, maxRefCount);
        addReferences(containerEventOutbound, containerEventInbound, sb, maxRefCount);

        return (!sb.isEmpty())
                ? sb.substring(0, sb.length()-1)
                : null;
    }

    private int addVesselCoordinatesReferences(ContainerEvent containerEventInbound, StringBuilder sb, int maxRefCount) {
        // Add Vessel Coordinates (Latitude and Longitude)
        if (containerEventInbound.getContainerEventSubmission().getTransportationDetails() != null &&
                containerEventInbound.getContainerEventSubmission().getTransportationDetails().getVesselDetails() != null &&
                containerEventInbound.getContainerEventSubmission().getTransportationDetails().getVesselDetails().getLastKnownCoordinates() != null) {
            if (!StringUtils.isBlank(containerEventInbound.getContainerEventSubmission().getTransportationDetails().getVesselDetails().getLastKnownCoordinates().getLatitude())) {
                sb.append(
                        String.format(GISFileSegmentFormat.DSTSREF315.getStringFormat()
                                , GISFileSegmentFormat.DSTSREF315.name()
                                , LATITUDE_REF_QUALIFIER
                                , containerEventInbound.getContainerEventSubmission().getTransportationDetails().getVesselDetails().getLastKnownCoordinates().getLatitude())
                ).append("\n");
                maxRefCount--;
            }
            if (!StringUtils.isBlank(containerEventInbound.getContainerEventSubmission().getTransportationDetails().getVesselDetails().getLastKnownCoordinates().getLongitude())) {
                sb.append(
                        String.format(GISFileSegmentFormat.DSTSREF315.getStringFormat()
                                , GISFileSegmentFormat.DSTSREF315.name()
                                , LONGITUDE_REF_QUALIFIER
                                , containerEventInbound.getContainerEventSubmission().getTransportationDetails().getVesselDetails().getLastKnownCoordinates().getLongitude())
                ).append("\n");
                maxRefCount--;
            }
        }
        return maxRefCount;
    }

    private int addReferences(ContainerEventOutbound containerEventOutbound, ContainerEvent containerEventInbound, StringBuilder sb, int maxRefCount) {
        Set<ReferenceType> includedReferences = getIncludedReferences(containerEventOutbound);

        // If includedReferences is empty, then only use CarrierBookingReference and BillOfLadingNumber from original inbound message
        // If includedReferences is not empty, then include matched references. Ensure CarrierBookingReference is always included
        boolean useMatchedReferences = true;
        if (includedReferences.isEmpty()) {
            useMatchedReferences = false;
            includedReferences = Set.of(ReferenceType.CarrierBookingReference, ReferenceType.BillOfLadingNumber);
        } else {
            includedReferences.add(ReferenceType.CarrierBookingReference);
        }
        Map<String, String> preferences = containerEventOutbound.getSubscription().getPreferences();
        boolean includeMultipleBLReferences =
                Boolean.parseBoolean(preferences != null ?containerEventOutbound.getSubscription().getPreferences().getOrDefault(ContainerEventPreferences.includeMultipleBLReferences.name(), "false") : "false");
        Map<ReferenceType, Set<Reference>> referenceMap = collectReferences(containerEventInbound,includedReferences, useMatchedReferences);

        maxRefCount = buildReferenceStrings(sb, referenceMap, includeMultipleBLReferences, maxRefCount);
        maxRefCount = addSealNumberReferences(containerEventOutbound, containerEventInbound, sb, maxRefCount);

        return maxRefCount;
    }

    private Map<ReferenceType, Set<Reference>> collectReferences(ContainerEvent containerEventInbound,
                                                                 Set<ReferenceType> includedReferences,
                                                                 boolean useMatchedReferences) {
        Map<ReferenceType, Set<Reference>> references = containerEventInbound.getContainerEventSubmission().getReferences().stream()
                .filter(reference -> !reference.isIgnoreForOutbound() && (includedReferences.contains(reference.getReferenceType())
                        || reference.getReferenceType() == ReferenceType.BillOfLadingNumber))
                        .collect(Collectors.groupingBy(Reference::getReferenceType, Collectors.toCollection(LinkedHashSet::new)));

        if (useMatchedReferences) {
            containerEventInbound.getEnrichedProperties().getMatchedReferences().stream()
                    .filter(reference -> !reference.isIgnoreForOutbound()
                            && includedReferences.contains(reference.getReferenceType()))
                    .collect(Collectors.groupingBy(Reference::getReferenceType, Collectors.toSet())).forEach((key,
                                                                                                              value) -> {
                        if (references.containsKey(key)) {
                            references.get(key).addAll(value);
                        } else {
                            references.put(key, value);
                        }
                    });
        }
        return references;
    }

    private int buildReferenceStrings(StringBuilder sb, Map<ReferenceType, Set<Reference>> referenceMap,
                                      boolean isMultipleBlReferenceAllowed, int refCount) {
        final int[] maxRefCount = {refCount};
        Set<ReferenceType> singleReferences = new HashSet<>();
        int allowedBLCount = isMultipleBlReferenceAllowed ? 9 : 1;
        REFERENCE_TYPE_ORDER.forEach(referenceType -> {
            if (referenceMap.containsKey(referenceType)) {
                Iterator<Reference> references = referenceMap.get(referenceType).iterator();
                int blRefCounter = 0;
                while (references.hasNext() && (maxRefCount[0] > 0)) {
                    Reference reference = references.next();

                    switch (reference.getReferenceType()) {
                        case PurchaseOrderNumber:
                            maxRefCount[0]--;
                            sb.append(
                                    String.format(GISFileSegmentFormat.DSTSREF315.getStringFormat()
                                            , GISFileSegmentFormat.DSTSREF315.name()
                                            , GIS_REFERENCE_QUALIFIER.get(reference.getReferenceType())
                                            , reference.getReferenceValue())
                            ).append("\n");
                            break;

                        case BillOfLadingNumber:
                            if (blRefCounter < allowedBLCount) {
                                maxRefCount[0]--;
                                blRefCounter++;
                                sb.append(
                                        String.format(GISFileSegmentFormat.DSTSREF315.getStringFormat()
                                                , GISFileSegmentFormat.DSTSREF315.name()
                                                , GIS_REFERENCE_QUALIFIER.get(reference.getReferenceType())
                                                , reference.getReferenceValue())
                                ).append("\n");
                            }
                            break;
                        case CarrierBookingReference:
                        case ContractPartyReferenceNumber:
                        case ConsigneeReferenceNumber:
                        case ShipperReferenceNumber:
                        case FreightForwarderRefNumber:
                            if (!singleReferences.contains(reference.getReferenceType())) {
                                maxRefCount[0]--;
                                singleReferences.add(reference.getReferenceType());
                                sb.append(
                                        String.format(GISFileSegmentFormat.DSTSREF315.getStringFormat()
                                                , GISFileSegmentFormat.DSTSREF315.name()
                                                , GIS_REFERENCE_QUALIFIER.get(reference.getReferenceType())
                                                , reference.getReferenceValue())
                                ).append("\n");
                            }
                            break;
                    }

                }
            }


        });

        return maxRefCount[0];
    }

    private Set<ReferenceType> getIncludedReferences(ContainerEventOutbound containerEventOutbound) {
        Map<String, String> preferences = containerEventOutbound.getSubscription().getPreferences();
        String referenceList = preferences != null ? preferences.get(ContainerEventPreferences.includeTransactionReferences.name()) : null;
        return (StringUtils.isBlank(referenceList))
                ? Collections.emptySet()
                : Arrays.stream(referenceList.split(","))
                .map(ReferenceType::valueOf)
                .collect(Collectors.toSet());
    }

    private int addSealNumberReferences(ContainerEventOutbound containerEventOutbound, ContainerEvent containerEventInbound, StringBuilder sb, int maxRefCount) {
        Map<String, String> preferences = containerEventOutbound.getSubscription().getPreferences();
        if (containerEventInbound.getContainerEventSubmission().getEquipmentDetails().getSealNumbers() != null &&
                Boolean.parseBoolean(preferences != null ? preferences.getOrDefault(ContainerEventPreferences.includeSealNumbers.name(), "false") : "false")) {
            Iterator<String> sealNumbers = containerEventInbound.getContainerEventSubmission().getEquipmentDetails().getSealNumbers().iterator();
            while (sealNumbers.hasNext() && (maxRefCount-- > 0)) {
                sb.append(
                        String.format(GISFileSegmentFormat.DSTSREF315.getStringFormat()
                                , GISFileSegmentFormat.DSTSREF315.name()
                                , SEAL_NUMBER_REF_QUALIFIER
                                , sealNumbers.next())
                ).append("\n");
            }
        }
        return maxRefCount;
    }

    private String buildDSTSDT315(ContainerEventOutbound containerEventOutbound, ContainerEvent containerEventInbound) {
/* GIS Elements
          - name: DSTSDT315_DateQua
          - name: DSTSDT315_Date
          - name: DSTSDT315_DateFormat
*/
        String dateValue = containerEventInbound.getContainerEventSubmission().getEventDateTime().getDateValue();
        LocalDateTime eventDateTime = containerEventInbound.getContainerEventSubmission().getEventDateTime().getDateFormat().toLocalDateTime(dateValue);
        String eventDateTimeString = DateFormat.CCYYMMDDHHMMSS.toString(eventDateTime) + "GMT";
        return String.format(GISFileSegmentFormat.DSTSDT315.getStringFormat()
                , GISFileSegmentFormat.DSTSDT315.name()
                , "334"
                , eventDateTimeString
                , "303"
        );
    }

    private String buildDSTSTXT315(ContainerEventOutbound containerEventOutbound, ContainerEvent containerEventInbound) {
/* GIS Elements
          - name: DSTSDT315_TxtCodeQua
          - name: DSTSDT315_FreeTxt
*/
        List<String> comments = containerEventInbound.getContainerEventSubmission().getComments();
        return (comments != null && !comments.isEmpty() && !StringUtils.isBlank(comments.get(0)))
                ? String.format(GISFileSegmentFormat.DSTSTXT315.getStringFormat()
                , GISFileSegmentFormat.DSTSTXT315.name()
                , "AAI"
                , comments.get(0))
                : "";
    }

    private String buildDSTSLOC315(ContainerEventOutbound containerEventOutbound, ContainerEvent containerEventInbound) {
/* GIS Elements
          - name: DSTSLOC315_LocQua
          - name: DSTSLOC315_LocID
          - name: DSTSLOC315_LocCodeQua
          - name: DSTSLOC315_LocResAgen
          - name: DSTSLOC315_LocPlace
          - name: DSTSLOC315_LocID1
          - name: DSTSLOC315_LocCodeQua1
          - name: DSTSLOC315_LocID2
          - name: DSTSLOC315_LocCodeQua2
*/

        Location eventLocation = containerEventInbound.getContainerEventSubmission().getEventLocation();
        Geography resolvedEventLocation = containerEventInbound.getEnrichedProperties().getEventLocationGeography();
        Optional<String> alias = getLocationAlias(containerEventOutbound, resolvedEventLocation.getUnLocode());
        return String.format(GISFileSegmentFormat.DSTSLOC315.getStringFormat()
                , GISFileSegmentFormat.DSTSLOC315.name()
                , "175"
                , alias.orElse(resolvedEventLocation.getUnLocode())
                , "139"
                , alias.isEmpty()?"UN":"ZZZ"
                , (StringUtils.isBlank(eventLocation.getName())) ? resolvedEventLocation.getLocationName() : eventLocation.getName()
                , ""
                , "162"
                , ""
                , "163"
        );
    }

    private String buildDTRANSMV315(ContainerEventOutbound containerEventOutbound, ContainerEvent containerEventInbound) {
/* GIS Elements
          - name: DTRANSMV315_TransQua
          - name: DTRANSMV315_ConRefNum
          - name: DTRANSMV315_TransMde
          - name: DTRANSMV315_CarrierID
          - name: DTRANSMV315_CarrierName
          - name: DTRANSMV315_TransID
          - name: DTRANSMV315_TransIDCde
          - name: DTRANSMV315_VslName
          - name: DTRANSMV315_Transnation
*/
        TransportationDetail transportationDetail = containerEventInbound.getContainerEventSubmission().getTransportationDetails();
        if (transportationDetail == null) {
            return "";
        }
        VesselDetail vesselDetail = transportationDetail.getVesselDetails();
        String transportId;
        String transportIdQualifier = "";
        String voyageNumber = StringUtils.isBlank(transportationDetail.getVoyageNumber()) ? "-----" : transportationDetail.getVoyageNumber();
        if (!StringUtils.isBlank(vesselDetail.getImoNumber())) {
            transportId = vesselDetail.getImoNumber();
            transportIdQualifier = "L";
        } else if (!StringUtils.isBlank(vesselDetail.getMmsiNumber())) {
            transportId = vesselDetail.getMmsiNumber();
            transportIdQualifier = "C";
        } else {
            transportId = "NONE";
        }

        return String.format(GISFileSegmentFormat.DTRANSMV315.getStringFormat()
                , GISFileSegmentFormat.DTRANSMV315.name()
                , "20"
                , voyageNumber
                , ""
                , StringUtils.isBlank(vesselDetail.getVesselOperator()) ? "": vesselDetail.getVesselOperator()
                , ""
                , transportId
                , transportIdQualifier
                , StringUtils.isBlank(vesselDetail.getVesselName()) ? "" :vesselDetail.getVesselName()
                , StringUtils.isBlank(vesselDetail.getVesselCountryFlag()) ? "" : vesselDetail.getVesselCountryFlag()
        );
    }

    private String buildDTRANLOC315(ContainerEventOutbound containerEventOutbound, ContainerEvent containerEventInbound) {
/* GIS Elements
          - name: DTRANLOC315_LocQua
          - name: DTRANLOC315_LocID
          - name: DTRANLOC315_LocCodeQua
          - name: DTRANLOC315_LocResAgen
          - name: DTRANLOC315_LocPlace
          - name: DTRANLOC315_DateQua
          - name: DTRANLOC315_Date
          - name: DTRANLOC315_DateFormat
*/

        if (containerEventInbound.getContainerEventSubmission().getTransportationDetails() == null ||
                containerEventInbound.getContainerEventSubmission().getTransportationDetails().getTransportationLocations() == null ||
                containerEventInbound.getContainerEventSubmission().getTransportationDetails().getTransportationLocations().isEmpty()) {
            return "";
        }

        Map<LocationType, Integer> locationTypeCounter = new EnumMap<>(LocationType.class);
        return containerEventInbound.getContainerEventSubmission().getTransportationDetails().getTransportationLocations()
                .stream()
                .filter(transportationLocation -> shouldProcessLocationType(containerEventOutbound, transportationLocation, locationTypeCounter))
                .flatMap(transportationLocation -> {

                    String locationPart = buildTransportationLocation(containerEventOutbound, containerEventInbound, transportationLocation);

                    // Get valid transportation dates
                    Set<TransportationDate> transportationDates = Objects.requireNonNullElse(transportationLocation.getTransportationDates(), new HashSet<TransportationDate>())
                            .stream()
                            .filter(transportationDate -> !transportationDate.isIgnoreForOutbound())
                            .collect(Collectors.toSet());

                    if (transportationDates.isEmpty()) {
                        return Stream.of(locationPart +
                                String.format(GISFileSegmentFormat.DTRANLOC315_DATE.getStringFormat()
                                        , ""
                                        , ""
                                        , ""));
                    } else {
                        return transportationDates.stream()
                                .map(transportationDate -> {
                                    return locationPart + buildTransportationLocationDate(transportationDate);
                                });
                    }
                })
                .collect(Collectors.joining("\n"));
    }

    private static Integer getLocationTypeCounter(Map<LocationType, Integer> locationTypeCount, TransportationLocation transportationLocation) {
        Integer locationTypeCounter = locationTypeCount.get(transportationLocation.getLocationType());
        if (locationTypeCounter != null) {
            locationTypeCounter = locationTypeCounter + 1;
        } else {
            locationTypeCounter = 1;
        }
        locationTypeCount.put(transportationLocation.getLocationType(),locationTypeCounter);
        return locationTypeCounter;
    }

    private static boolean shouldProcessLocationType(ContainerEventOutbound containerEventOutbound,
                                                     TransportationLocation transportationLocation, Map<LocationType, Integer> locationTypeCount) {
        Map<String, String> preferences  = containerEventOutbound.getSubscription().getPreferences();
        boolean shouldSendTranshipmentLocationInIFSTAAndMultipleLocationTypes =
                Boolean.parseBoolean(preferences != null ? preferences.getOrDefault(ContainerEventPreferences.includeTranshipmentPortsInIFTSTAAndMultipleLocationTypes.name(), "false") : "false");
        Integer locationTypeCounter = getLocationTypeCounter(locationTypeCount, transportationLocation);

        // When the preference is not selected don't send transhipment ports in EDIFACT o/b
        if (LocationType.TransshipmentLocation == transportationLocation.getLocationType()
                && !shouldSendTranshipmentLocationInIFSTAAndMultipleLocationTypes
                && (StatusEventEnvelopeCode.EDIFACT == containerEventOutbound.getGisOutboundDetails().getOutboundEnvelopeCode()
                    || StatusEventEnvelopeCode.FF == containerEventOutbound.getGisOutboundDetails().getOutboundEnvelopeCode())) {
            return false;
        }

        // When the preference is not selected, send only one location type per outbound for non-IFTSTA/XML
        if (!shouldSendTranshipmentLocationInIFSTAAndMultipleLocationTypes
                && locationTypeCounter > 1 && StatusEventEnvelopeCode.XML != containerEventOutbound.getGisOutboundDetails().getOutboundEnvelopeCode()) {
            return false;
        }

        return !transportationLocation.isIgnoreForOutbound();
    }

    private String buildTransportationLocation(ContainerEventOutbound containerEventOutbound,
                                               ContainerEvent containerEventInbound,
                                               TransportationLocation transportationLocation) {
        Geography resolvedLocation = containerEventInbound.getEnrichedProperties().getTransportationLocationGeography().get(transportationLocation.getId());
        Optional<String> alias = getLocationAlias(containerEventOutbound, resolvedLocation.getUnLocode());
        return String.format(GISFileSegmentFormat.DTRANLOC315.getStringFormat()
                , GISFileSegmentFormat.DTRANLOC315.name()
                , GIS_LOCATION_QUALIFIER.get(transportationLocation.getLocationType())
                , alias.orElse(resolvedLocation.getUnLocode())
                , "139"
                , alias.isEmpty() ? "UN" : "ZZZ"
                , (StringUtils.isBlank(transportationLocation.getName()))
                        ? resolvedLocation.getLocationName()
                        : transportationLocation.getName());
    }

    private String buildTransportationLocationDate(TransportationDate transportationDate) {
        String dateValue = transportationDate.getDateTime().getDateValue();
        LocalDateTime transportationDateTime = transportationDate.getDateTime().getDateFormat().toLocalDateTime(dateValue);
        String transportationDateTimeString = DateFormat.CCYYMMDDHHMMSS.toString(transportationDateTime) + "GMT";
        return String.format(GISFileSegmentFormat.DTRANLOC315_DATE.getStringFormat()
                , GIS_LOCATION_DATE_QUALIFIER.get(transportationDate.getDateType())
                , transportationDateTimeString
                , "303"
        );
    }

    private String buildDEQUIPM315(ContainerEventOutbound containerEventOutbound, ContainerEvent containerEventInbound) {
/* GIS Elements
          - name: DEQUIPM315_EQDQua
          - name: DEQUIPM315_EquipID
          - name: DEQUIPM315_EquipType
          - name: DEQUIPM315_EquipSupp
          - name: DEQUIPM315_EmptyFullInd
*/
        EquipmentDetail equipmentDetail = containerEventInbound.getContainerEventSubmission().getEquipmentDetails();
        ContainerType resolvedContainerType = containerEventInbound.getEnrichedProperties().getIsoContainerType();
        Map<String, String> preferences = containerEventOutbound.getSubscription().getPreferences();
        String isoCode = (resolvedContainerType == null)
                ? equipmentDetail.getEquipmentSizeTypeCode()
                : (Boolean.parseBoolean(preferences != null ? preferences.getOrDefault(ContainerEventPreferences.isoContainerCodeToGroupCode.name(), "false") :"false"))
                ? resolvedContainerType.getGroupCode()
                : resolvedContainerType.getTypeCode();
        return String.format(GISFileSegmentFormat.DEQUIPM315.getStringFormat()
                , GISFileSegmentFormat.DEQUIPM315.name()
                , "CN"
                , equipmentDetail.getEquipmentReference().length() > 17 ? equipmentDetail.getEquipmentReference().substring(0,17) : equipmentDetail.getEquipmentReference()
                , isoCode
                , ""
                , (equipmentDetail.getEmptyIndicatorCode() == null)
                        ? ""
                        : (EmptyIndicatorCode.Empty == equipmentDetail.getEmptyIndicatorCode()) ? "E" : "L"
        );
    }

    private String buildDEQUIP2315(ContainerEventOutbound containerEventOutbound, ContainerEvent containerEventInbound) {
        EquipmentDetail equipmentDetail = containerEventInbound.getContainerEventSubmission().getEquipmentDetails();
        Map<String, String> preferences = containerEventOutbound.getSubscription().getPreferences();
        boolean shouldIncludeEquipmentReferenceUpto35Characters =
                (Boolean.parseBoolean(preferences != null ? preferences.getOrDefault(ContainerEventPreferences.includeBrkBlkRoRo.name(), "false") : "false"))
                        && equipmentDetail.getEquipmentReference().length() > 17;

        if (shouldIncludeEquipmentReferenceUpto35Characters) {
            return String.format(GISFileSegmentFormat.DEQUIP2315.getStringFormat()
                    , GISFileSegmentFormat.DEQUIP2315.name()
                    , "CN"
                    , equipmentDetail.getEquipmentReference()
            );
        } else {
            return "";
        }
    }

    private String getScacCode(ContainerEventOutbound containerEventOutbound, ContainerEvent containerEventInbound) {
        Optional<NetworkParticipant> customer = participantService.getByInttraCompanyId(containerEventOutbound.getSubscription().getInttraCompanyId().toString());
        if (customer.isPresent()) {
            Alias participantAlias = participantService.getAliasForParticipant(customer.get().getId(), containerEventInbound.getEnrichedProperties().getCarrierNetworkParticipant().getId());
            if (participantAlias != null && participantAlias.isActive() && participantAlias.isPrime()) {
                return participantAlias.getAlias();
            }
        }
        return containerEventInbound.getEnrichedProperties().getCarrierNetworkParticipant().getScacCode();
    }

    private Optional<String> getLocationAlias(ContainerEventOutbound containerEventOutbound, String unloc) {
        Optional<NetworkParticipant> customer = participantService.getByInttraCompanyId(containerEventOutbound.getSubscription().getInttraCompanyId().toString());
        if (customer.isPresent()) {
            Optional<com.inttra.mercury.visibility.common.networkservices.geography.model.Alias> geoAlias = geographyResolutionService.getAliasByUnlocCodeAndOwner(unloc, customer.get().getId());
            if (geoAlias.isPresent() && geoAlias.get().isPrime()) {
                return Optional.of(geoAlias.get().getAlias());
            }
        }
        return Optional.empty();
    }
}