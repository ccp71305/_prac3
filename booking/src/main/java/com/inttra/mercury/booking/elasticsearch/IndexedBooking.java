package com.inttra.mercury.booking.elasticsearch;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class IndexedBooking implements Record {

    private java.util.Date expiresOn;

    private Set<String> companyIds;

    private OffsetDateTime createdDateUtc;

    private OffsetDateTime lastModifiedDateUtc;

    private String state;

    private String bookerName;

    private String shipperName;

    private String forwarderName;

    private String consigneeName;

    private String contractPartyName;

    private String carrierName;

    private String inttraReferenceNumber;

    private String carrierReferenceNumber;

    private String contractNumber;

    private List<String> shipperReferenceNumbers;

    private List<String> forwarderReferenceNumbers;

    private List<String> purchaseOrderNumbers;

    private List<String> billOfLadingNumbers;

    private String tariffNumber;

    private List<String> contractPartyReferenceNumbers;

    private List<String> consigneeReferenceNumbers;

    private IndexedLocation placeOfCarrierReceipt;

    private LocalDateTime placeOfCarrierReceiptEstimatedDepartureDate;

    private String placeOfCarrierReceiptEstimatedDepartureDateAsSubmitted;

    private String placeOfCarrierReceiptEstimatedDepartureDateAsSubmittedFormat;

    private boolean placeOfCarrierReceiptEstimatedDepartureDateAsSubmittedHasTimeComponent;

    private LocalDateTime placeOfCarrierReceiptEarliestDepartureDate;

    private String placeOfCarrierReceiptEarliestDepartureDateAsSubmitted;

    private String placeOfCarrierReceiptEarliestDepartureDateAsSubmittedFormat;

    private boolean placeOfCarrierReceiptEarliestDepartureDateAsSubmittedHasTimeComponent;

    private LocalDateTime firstLegCutoffDate;

    private String firstLegCutoffDateAsSubmitted;

    private String firstLegCutoffDateAsSubmittedFormat;

    private boolean firstLegCutoffDateAsSubmittedHasTimeComponent;

    private IndexedLocation portOfLoad;

    private LocalDateTime portOfLoadEstimatedDepartureDate;

    private String portOfLoadEstimatedDepartureDateAsSubmitted;

    private String portOfLoadEstimatedDepartureDateAsSubmittedFormat;

    private boolean portOfLoadEstimatedDepartureDateAsSubmittedHasTimeComponent;

    private LocalDateTime portOfLoadEarliestDepartureDate;

    private String portOfLoadEarliestDepartureDateAsSubmitted;

    private String portOfLoadEarliestDepartureDateAsSubmittedFormat;

    private boolean portOfLoadEarliestDepartureDateAsSubmittedHasTimeComponent;

    private LocalDateTime mainCarriageCutoffDate;

    private String mainCarriageCutoffDateAsSubmitted;

    private String mainCarriageCutoffDateAsSubmittedFormat;

    private boolean mainCarriageCutoffDateAsSubmittedHasTimeComponent;

    private String mainCarriageVesselName;

    private String mainCarriageConveyanceNumber;

    private String firstLegVesselName;

    private String firstLegConveyanceNumber;

    private IndexedLocation placeOfCarrierDelivery;

    private LocalDateTime placeOfCarrierDeliveryEstimatedArrivalDate;

    private String placeOfCarrierDeliveryEstimatedArrivalDateAsSubmitted;

    private String placeOfCarrierDeliveryEstimatedArrivalDateAsSubmittedFormat;

    private boolean placeOfCarrierDeliveryEstimatedArrivalDateAsSubmittedHasTimeComponent;

    private LocalDateTime placeOfCarrierDeliveryLatestDeliveryDate;

    private String placeOfCarrierDeliveryLatestDeliveryDateAsSubmitted;

    private String placeOfCarrierDeliveryLatestDeliveryDateAsSubmittedFormat;

    private boolean placeOfCarrierDeliveryLatestDeliveryDateAsSubmittedHasTimeComponent;

    private String shipmentId;

    private String parentInttraReferenceNumber;

    private List<String> childInttraReferenceNumbers;

    private String lastModifiedBy;

    private LocalDateTime vgmCutoffDate;

    private String vgmCutoffDateAsSubmitted;

    private String vgmCutoffDateAsSubmittedFormat;

    private boolean vgmCutoffDateAsSubmittedHasTimeComponent;

    private LocalDateTime documentationCutoffDate;

    private String documentationCutoffDateAsSubmitted;

    private String documentationCutoffDateAsSubmittedFormat;

    private boolean documentationCutoffDateAsSubmittedHasTimeComponent;

    private String fullContainerDropoffLocation;

    private Integer numContainers;

    private LocalDateTime fullContainerDropoffLocationCutoffDate;

    private String fullContainerDropoffLocationCutoffDateAsSubmitted;

    private String fullContainerDropoffLocationCutoffDateAsSubmittedFormat;

    private boolean fullContainerDropoffLocationCutoffDateAsSubmittedHasTimeComponent;

    private List<String> containerTypes;

    private String carrierIdAndName;

    private String carrierScac;

    private String carrierId;

    private Channel channel;

    private String createdBy;

    private String createdByAndFullName;

    private IndexedLocation portOfDischarge;

    private LocalDateTime portOfDischargeEstimatedArrivalDate;

    private String portOfDischargeEstimatedArrivalDateAsSubmitted;

    private String portOfDischargeEstimatedArrivalDateAsSubmittedFormat;

    private boolean portOfDischargeEstimatedArrivalDateAsSubmittedHasTimeComponent;

    private LocalDateTime portOfDischargeLatestDeliveryDate;

    private String portOfDischargeLatestDeliveryDateAsSubmitted;

    private String portOfDischargeLatestDeliveryDateAsSubmittedFormat;

    private boolean portOfDischargeLatestDeliveryDateAsSubmittedHasTimeComponent;

    private boolean nonInttraBooking = false;

    private Boolean complianceRisk;

    private String latestShipperReferenceNumber;

    private boolean coreBooking = false;

    public IndexedBooking(Booking booking) {

        expiresOn = booking.getExpiresOn();
        companyIds = booking.calcAllCompanyIdsWithAccess();

        // refer to numbered data elements defined at
        // https://inttra.atlassian.net/wiki/spaces/TRIR/pages/101155090/Booking+Search

        createdDateUtc = booking.calcCreatedDateUtc() != null ? booking.calcCreatedDateUtc() : null; // 1
        lastModifiedDateUtc = booking.calcLastModifiedDateUtc() != null ? booking.calcLastModifiedDateUtc() : null; // 2
        state = booking.calcState() != null ? booking.calcState().getDisplayCode() : null; // 4
        bookerName = booking.getBookerName(); // 5
        shipperName = booking.getShipperName(); // 6
        forwarderName = booking.getForwarderName(); // 7
        consigneeName = booking.getConsigneeName(); // 8
        contractPartyName = booking.getContractPartyName(); // 9
        carrierName = booking.getCarrierName(); // 10
        inttraReferenceNumber = booking.getInttraReferenceNumber(); // 11
        carrierReferenceNumber = booking.getCarrierReferenceNumber(); // 12
        contractNumber = booking.calcContractNumber(); // 13
        shipperReferenceNumbers = booking.calcShipperReferenceNumbers(); // 14
        forwarderReferenceNumbers = booking.calcForwarderReferenceNumbers(); // 15
        purchaseOrderNumbers = booking.calcPurchaseOrderNumbers(); // 16
        billOfLadingNumbers = booking.calcBillOfLadingNumbers(); // 17
        tariffNumber = booking.calcTariffNumber(); // 18
        contractPartyReferenceNumbers = booking.calcContractPartyReferenceNumbers(); // 19
        consigneeReferenceNumbers = booking.calcConsigneeReferenceNumbers(); // 20

        Location placeOfCarrierReceiptLocation = booking.calcPlaceOfReceipt();
        LocationAdditionalInfo enrichedPlaceOfCarrierReceiptLocation = booking.calcEnrichedLocation(placeOfCarrierReceiptLocation);
        placeOfCarrierReceipt = placeOfCarrierReceiptLocation != null || enrichedPlaceOfCarrierReceiptLocation != null ? new IndexedLocation(placeOfCarrierReceiptLocation, enrichedPlaceOfCarrierReceiptLocation) : null; // 21

        LocationDate plorEstimatedDeparture = booking.calcPlaceOfReceiptEstimatedDepartureDate();
        if (plorEstimatedDeparture != null) {
            placeOfCarrierReceiptEstimatedDepartureDate = toLocalDateTime(plorEstimatedDeparture); // 22
            placeOfCarrierReceiptEstimatedDepartureDateAsSubmitted = plorEstimatedDeparture.getDateValue();
            placeOfCarrierReceiptEstimatedDepartureDateAsSubmittedFormat = String.valueOf(plorEstimatedDeparture.getDateFormat());
            placeOfCarrierReceiptEstimatedDepartureDateAsSubmittedHasTimeComponent =
                    Optional.ofNullable(plorEstimatedDeparture.getDateFormat()).map(x -> x.hasTimeComponent()).orElse(false);
        }

        LocationDate plorEarliestDeparture = booking.calcPlaceOfReceiptEarliestDepartureDate();
        if (plorEarliestDeparture != null) {
            placeOfCarrierReceiptEarliestDepartureDate = toLocalDateTime(plorEarliestDeparture);
            placeOfCarrierReceiptEarliestDepartureDateAsSubmitted = plorEarliestDeparture.getDateValue();
            placeOfCarrierReceiptEarliestDepartureDateAsSubmittedFormat = String.valueOf(plorEarliestDeparture.getDateFormat());
            placeOfCarrierReceiptEarliestDepartureDateAsSubmittedHasTimeComponent =
                    Optional.ofNullable(plorEarliestDeparture.getDateFormat()).map(x -> x.hasTimeComponent()).orElse(false);
        }

        LocationDate firstLegCutoff = booking.calcFirstLegCutoffDate();
        if (firstLegCutoff != null) {
            firstLegCutoffDate = toLocalDateTime(firstLegCutoff); // 23
            firstLegCutoffDateAsSubmitted = firstLegCutoff.getDateValue();
            firstLegCutoffDateAsSubmittedFormat = String.valueOf(firstLegCutoff.getDateFormat());
            firstLegCutoffDateAsSubmittedHasTimeComponent =
                    Optional.ofNullable(firstLegCutoff.getDateFormat()).map(x -> x.hasTimeComponent()).orElse(false);
        }

        Location portOfLoadLocation = booking.calcPortOfLoad();
        LocationAdditionalInfo enrichedPortOfLoadLocation = booking.calcEnrichedLocation(portOfLoadLocation);
        portOfLoad = portOfLoadLocation != null || enrichedPortOfLoadLocation != null ? new IndexedLocation(portOfLoadLocation, enrichedPortOfLoadLocation) : null; // 24

        LocationDate polEarliestDeparture = booking.calcPortOfLoadEarliestDepartureDate();
        if (polEarliestDeparture != null) {
            portOfLoadEarliestDepartureDate = toLocalDateTime(polEarliestDeparture); // 25
            portOfLoadEarliestDepartureDateAsSubmitted = polEarliestDeparture.getDateValue();
            portOfLoadEarliestDepartureDateAsSubmittedFormat = String.valueOf(polEarliestDeparture.getDateFormat());
            portOfLoadEarliestDepartureDateAsSubmittedHasTimeComponent =
                    Optional.ofNullable(polEarliestDeparture.getDateFormat()).map(x -> x.hasTimeComponent()).orElse(false);
        }

        LocationDate polEstimatedDeparture = booking.calcPortOfLoadEstimatedDepartureDate();
        if (polEstimatedDeparture != null) {
            portOfLoadEstimatedDepartureDate = toLocalDateTime(polEstimatedDeparture); // 25
            portOfLoadEstimatedDepartureDateAsSubmitted = polEstimatedDeparture.getDateValue();
            portOfLoadEstimatedDepartureDateAsSubmittedFormat = String.valueOf(polEstimatedDeparture.getDateFormat());
            portOfLoadEstimatedDepartureDateAsSubmittedHasTimeComponent =
                    Optional.ofNullable(polEstimatedDeparture.getDateFormat()).map(x -> x.hasTimeComponent()).orElse(false);
        }

        LocationDate mainCarriageCutoff = booking.calcMainCarriageCutoffDate();
        if (mainCarriageCutoff != null) {
            mainCarriageCutoffDate = toLocalDateTime(mainCarriageCutoff); // 26
            mainCarriageCutoffDateAsSubmitted = mainCarriageCutoff.getDateValue();
            mainCarriageCutoffDateAsSubmittedFormat = String.valueOf(mainCarriageCutoff.getDateFormat());
            mainCarriageCutoffDateAsSubmittedHasTimeComponent =
                    Optional.ofNullable(mainCarriageCutoff.getDateFormat()).map(x -> x.hasTimeComponent()).orElse(false);
        }

        mainCarriageVesselName = booking.calcMainCarriageVesselName(); // 27
        mainCarriageConveyanceNumber = booking.calcMainCarriageConveyanceNumber(); // 28
        firstLegVesselName = booking.calcFirstLegVesselName(); // 29
        firstLegConveyanceNumber = booking.calcFirstLegConveyanceNumber(); // 30

        Location placeOfCarrierDeliveryLocation = booking.calcPlaceOfDelivery();
        LocationAdditionalInfo enrichedPlaceOfCarrierDeliveryLocation = booking.calcEnrichedLocation(placeOfCarrierDeliveryLocation);
        placeOfCarrierDelivery = placeOfCarrierDeliveryLocation != null || enrichedPlaceOfCarrierDeliveryLocation != null ? new IndexedLocation(placeOfCarrierDeliveryLocation, enrichedPlaceOfCarrierDeliveryLocation) : null; // 31

        LocationDate plodEstimatedArrivalDate = booking.calcPlaceOfDeliveryEstimatedArrivalDate();
        if (plodEstimatedArrivalDate != null) {
            placeOfCarrierDeliveryEstimatedArrivalDate = toLocalDateTime(plodEstimatedArrivalDate); // 32
            placeOfCarrierDeliveryEstimatedArrivalDateAsSubmitted = plodEstimatedArrivalDate.getDateValue();
            placeOfCarrierDeliveryEstimatedArrivalDateAsSubmittedFormat = String.valueOf(plodEstimatedArrivalDate.getDateFormat());
            placeOfCarrierDeliveryEstimatedArrivalDateAsSubmittedHasTimeComponent =
                    Optional.ofNullable(plodEstimatedArrivalDate.getDateFormat()).map(x -> x.hasTimeComponent()).orElse(false);
        }

        LocationDate plodLatestDeliveryDate = booking.calcPlaceOfDeliveryLatestDeliveryDate();
        if (plodLatestDeliveryDate != null) {
            placeOfCarrierDeliveryLatestDeliveryDate = toLocalDateTime(plodLatestDeliveryDate); // 32
            placeOfCarrierDeliveryLatestDeliveryDateAsSubmitted = plodLatestDeliveryDate.getDateValue();
            placeOfCarrierDeliveryLatestDeliveryDateAsSubmittedFormat = String.valueOf(plodLatestDeliveryDate.getDateFormat());
            placeOfCarrierDeliveryLatestDeliveryDateAsSubmittedHasTimeComponent =
                    Optional.ofNullable(plodLatestDeliveryDate.getDateFormat()).map(x -> x.hasTimeComponent()).orElse(false);
        }

        shipmentId = booking.getShipmentId(); // 33
        parentInttraReferenceNumber = booking.calcParentInttraReferenceNumber(); // 34
        childInttraReferenceNumbers = booking.calcChildInttraReferenceNumbers(); // 35
        lastModifiedBy = booking.calcLastModifiedBy(); // 36

        Date vgmCutoff = booking.calcVgmCutoffDate();
        if (vgmCutoff != null) {
            vgmCutoffDate = toLocalDateTime(vgmCutoff); // 37
            vgmCutoffDateAsSubmitted = vgmCutoff.getDateValue();
            vgmCutoffDateAsSubmittedFormat = String.valueOf(vgmCutoff.getDateFormat());
            vgmCutoffDateAsSubmittedHasTimeComponent =
                    Optional.ofNullable(vgmCutoff.getDateFormat()).map(x -> x.hasTimeComponent()).orElse(false);
        }

        Date documentationCutoff = booking.calcDocumentationCutoffDate();
        if (documentationCutoff != null) {
            documentationCutoffDate = toLocalDateTime(booking.calcDocumentationCutoffDate()); // 38
            documentationCutoffDateAsSubmitted = documentationCutoff.getDateValue();
            documentationCutoffDateAsSubmittedFormat = String.valueOf(documentationCutoff.getDateFormat());
            documentationCutoffDateAsSubmittedHasTimeComponent =
                    Optional.ofNullable(documentationCutoff.getDateFormat()).map(x -> x.hasTimeComponent()).orElse(false);
        }

        fullContainerDropoffLocation = booking.calcFullContainerDropoffLocation(); // 39
        numContainers = booking.calcNumContainers(); // 40

        Date fullContainerDropoffLocationCutoff = booking.calcFullContainerDropoffLocationCutoffDate();
        if (fullContainerDropoffLocationCutoff != null) {
            fullContainerDropoffLocationCutoffDate = toLocalDateTime(fullContainerDropoffLocationCutoff); // 41
            fullContainerDropoffLocationCutoffDateAsSubmitted = fullContainerDropoffLocationCutoff.getDateValue();
            fullContainerDropoffLocationCutoffDateAsSubmittedFormat = String.valueOf(fullContainerDropoffLocationCutoff.getDateFormat());
            fullContainerDropoffLocationCutoffDateAsSubmittedHasTimeComponent =
                    Optional.ofNullable(fullContainerDropoffLocationCutoff.getDateFormat()).map(x -> x.hasTimeComponent()).orElse(false);
        }

        containerTypes = booking.calcContainerTypes(); // 42
        carrierIdAndName = calcNameAndDisplayName(booking.getCarrierId(), booking.getCarrierName()); // 43
        TransactionParty resolvedCarrier = booking.calcEnrichedParty(PartyRole.Carrier);
        carrierScac = resolvedCarrier != null ? resolvedCarrier.getPartyScac() : null; // 44
        carrierId = booking.getCarrierId(); // 45
        channel = booking.getChannel(); // 46
        createdBy = booking.calcCreatedBy();
        createdByAndFullName = calcNameAndDisplayName(createdBy, booking.calcCreatedByFullName());

        Location portOfDischargeLocation = booking.calcPortOfDischarge();
        LocationAdditionalInfo enrichedPortOfDischargeLocation = booking.calcEnrichedLocation(portOfDischargeLocation);
        portOfDischarge = portOfDischargeLocation != null || enrichedPortOfDischargeLocation != null ? new IndexedLocation(portOfDischargeLocation, enrichedPortOfDischargeLocation) : null; // 47

        LocationDate podLatestDelivery = booking.calcPortOfDischargeLatestDeliveryDate();
        if (podLatestDelivery != null) {
            portOfDischargeLatestDeliveryDate = toLocalDateTime(podLatestDelivery); // 48
            portOfDischargeLatestDeliveryDateAsSubmitted = podLatestDelivery.getDateValue();
            portOfDischargeLatestDeliveryDateAsSubmittedFormat = String.valueOf(podLatestDelivery.getDateFormat());
            portOfDischargeLatestDeliveryDateAsSubmittedHasTimeComponent =
                    Optional.ofNullable(podLatestDelivery.getDateFormat()).map(x -> x.hasTimeComponent()).orElse(false);
        }

        LocationDate podEstimatedArrival = booking.calcPortOfDischargeEstimatedArrivalDate();
        if (podEstimatedArrival != null) {
            portOfDischargeEstimatedArrivalDate = toLocalDateTime(podEstimatedArrival); // 48
            portOfDischargeEstimatedArrivalDateAsSubmitted = podEstimatedArrival.getDateValue();
            portOfDischargeEstimatedArrivalDateAsSubmittedFormat = String.valueOf(podEstimatedArrival.getDateFormat());
            portOfDischargeEstimatedArrivalDateAsSubmittedHasTimeComponent =
                    Optional.ofNullable(podEstimatedArrival.getDateFormat()).map(x -> x.hasTimeComponent()).orElse(false);
        }

        nonInttraBooking = booking.isNonInttraBooking();

        latestShipperReferenceNumber = booking.calcLatestShipperReferenceNumber();

        coreBooking = booking.isCoreBooking();

    }

    @Override
    public String getId() {
        return getInttraReferenceNumber();
    }

    static LocalDateTime toLocalDateTime(Date date) {
        return date != null ? date.getLocalDateTime() : null;
    }

    public static final String calcNameAndDisplayName(String name, String displayName) {
        return String.format("%s|%s", name, displayName);
    }

}
