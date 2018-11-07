package com.inttra.mercury.booking.outbound.email.subject;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.outbound.services.EmailReferences;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class SuccessSubjectGenerator {

    public static final int MAX_SUBJECT_LENGTH = 256;

    public String generateSuccessSubject(Map<String, Object> vars) {

        if (showDangerousGoodsSubject(vars)) {
            return generateDangerousGoodsSubject(vars);
        } else {
            return generateLongSubject(vars);
        }
    }

    public String generateDangerousGoodsSubject(Map<String, Object> vars) {
        List<String> subjectDetails = new ArrayList<>();
        Contract contract = (Contract) vars.get("Contract");

        subjectDetails.add("Hazmat " + vars.get("SubjectTitle"));
        if(!Strings.isNullOrEmpty(contract.getCarrierReferenceNumber())) {
            subjectDetails.add("Carrier Booking Number " + contract.getCarrierReferenceNumber());
        } else if (!Strings.isNullOrEmpty((String) vars.get("CarrierBookingNumber"))) {
            subjectDetails.add("Carrier Booking Number " + vars.get("CarrierBookingNumber"));
        }
        if(!Strings.isNullOrEmpty(contract.getInttraReference())) {
            subjectDetails.add("INTTRA Reference Number " + contract.getInttraReference());
        }
        String subject = subjectDetails.stream().collect(Collectors.joining(", "));
        return StringUtils.abbreviate(subject, MAX_SUBJECT_LENGTH);
    }

    public String generateShortSubject(Map<String, Object> vars) {
        List<String> subjectDetails = new ArrayList<>();
        Contract contract = (Contract) vars.get("Contract");

        subjectDetails.add((String)vars.get("SubjectTitle"));
        if(!Strings.isNullOrEmpty(contract.getCarrierReferenceNumber())) {
            subjectDetails.add("Carrier Booking Number=" + contract.getCarrierReferenceNumber());
        } else if (!Strings.isNullOrEmpty((String) vars.get("CarrierBookingNumber"))) {
            subjectDetails.add("Carrier Booking Number=" + vars.get("CarrierBookingNumber"));
        }

        String shipperReferenceNumber = getShipperReferenceNumber(vars);
        if(!Strings.isNullOrEmpty(shipperReferenceNumber)) {
            subjectDetails.add("Shippers Reference Number=" + shipperReferenceNumber);
        }

        String forwardersReferenceNumber = getForwardersReferenceNumber(vars);
        if(!Strings.isNullOrEmpty(forwardersReferenceNumber)) {
            subjectDetails.add("Forwarders Reference Number=" + forwardersReferenceNumber);
        }

        if(!Strings.isNullOrEmpty(contract.getInttraReference())) {
            subjectDetails.add("INTTRA Reference Number=" + contract.getInttraReference());
        }

        String subject = subjectDetails.stream().collect(Collectors.joining(", "));
        return StringUtils.abbreviate(subject, MAX_SUBJECT_LENGTH);

    }

    public String generateLongSubject(Map<String, Object> vars) {

        List<String> subjectDetails = new ArrayList<>();
        Contract contract = (Contract) vars.get("Contract");

        subjectDetails.add((String)vars.get("SubjectTitle"));
        subjectDetails.add("IR=" + contract.getInttraReference());
        subjectDetails.add("REV=" + vars.get("Version"));
        TransactionParty carrierParty = (TransactionParty) vars.get("Carrier");
        if (carrierParty != null) {
            // Display alias or scac or company id
            String displayValue = getAliasScacOrCompanyId(carrierParty);
            if (displayValue != null) {
                subjectDetails.add("CARR=" + displayValue);
            }
        }

        if (StringUtils.isNotEmpty(contract.getCarrierReferenceNumber())) {
            subjectDetails.add("BN=" + contract.getCarrierReferenceNumber());
        } else if (StringUtils.isNotEmpty((String) vars.get("CarrierBookingNumber"))) {
            subjectDetails.add("BN=" + vars.get("CarrierBookingNumber"));
        }

        if (contract instanceof BookingRequestContract) {
            List<BRReference> billOfLadingNumbers = (List<BRReference>) vars.get("BillOfLadingNumber");
            if (billOfLadingNumbers != null && billOfLadingNumbers.size() == 1) {
                subjectDetails.add("BM=" + billOfLadingNumbers.get(0).getReferenceValue());
            }
        } else if (contract instanceof ConfirmPendingMessage) {
            List<BCReference> billOfLadingNumbers = (List<BCReference>) vars.get("BillOfLadingNumber");
            if (billOfLadingNumbers != null && billOfLadingNumbers.size() == 1) {
                subjectDetails.add("BM=" + billOfLadingNumbers.get(0).getReferenceValue());
            }
        }

        if (contract instanceof BookingRequestContract) {

            BookingRequestContract requestAmend = (BookingRequestContract) contract;
            List<BRReference> shipmentId = (List<BRReference>) vars.get("ShipmentID");
            if (shipmentId != null && shipmentId.size() > 0) {
                subjectDetails.add("SID=" + shipmentId.get(0).getReferenceValue());
            } else if (requestAmend.getShipmentId() != null){
                subjectDetails.add("SID=" + requestAmend.getShipmentId());
            }
            List<BRReference> shipperReferenceNumber = (List<BRReference>) vars.get("ShipperReferenceNumber");
            if (shipperReferenceNumber != null && shipperReferenceNumber.size() > 0) {
                subjectDetails.add("SR=" + shipperReferenceNumber.get(0).getReferenceValue());
            }
            List<BRReference> forwardReferenceNumber = (List<BRReference>) vars.get("FreightForwarderRefNumber");
            if (forwardReferenceNumber != null && forwardReferenceNumber.size() > 0) {
                subjectDetails.add("FFR=" + forwardReferenceNumber.get(0).getReferenceValue());
            }

        } else {

            // References values for SID, SR and FFR must be promoted from latest customer version if available.
            EmailReferences referenceNumberFromRequestAmend = (EmailReferences) vars.get("ReferenceNumberFromRequestAmend");
            if (referenceNumberFromRequestAmend != null) {
                if (StringUtils.isNotEmpty(referenceNumberFromRequestAmend.getShipmentID())) {
                    subjectDetails.add("SID=" + referenceNumberFromRequestAmend.getShipmentID());
                }
                if (StringUtils.isNotEmpty(referenceNumberFromRequestAmend.getShipperReferenceNumber())) {
                    subjectDetails.add("SR=" + referenceNumberFromRequestAmend.getShipperReferenceNumber());
                }
                if (StringUtils.isNotEmpty(referenceNumberFromRequestAmend.getFreightForwarderRefNumber())) {
                    subjectDetails.add("FFR=" + referenceNumberFromRequestAmend.getFreightForwarderRefNumber());
                }
            }
        }

        TransactionParty bookerParty = (TransactionParty) vars.get("Booker");
        if (bookerParty != null) {
            String displayValue = getAliasScacOrCompanyId(bookerParty);
            if (StringUtils.isNotEmpty(displayValue)) {
                subjectDetails.add("BPC=" + displayValue);
            }
        }

        Location placeOfReceipt = (Location) vars.get("PlaceOfReceipt");
        if (placeOfReceipt != null) {
            subjectDetails.add("PLR=" + placeOfReceipt.getIdentifierValue());
        }
        Leg firstMainCarriage = (Leg) vars.get("FirstMainCarriage");
        if (firstMainCarriage != null) {
            Location startLocation = firstMainCarriage.getStartLocation();
            if (startLocation != null) {
                String pol = getUnlocOrCityName(startLocation);
                subjectDetails.add("POL=" + pol);
            }
        }
        Leg lastMainCarriage = (Leg) vars.get("LastMainCarriage");
        if (lastMainCarriage != null) {
            Location endLocation = lastMainCarriage.getEndLocation();
            if (endLocation != null) {
                String pod = getUnlocOrCityName(endLocation);
                subjectDetails.add("POD=" + pod);
            }
        }
        Location placeOfDelivery = (Location) vars.get("PlaceOfDelivery");
        if (placeOfDelivery != null) {
            subjectDetails.add("PLD=" + placeOfDelivery.getIdentifierValue());
        }

        Object bookingOffice = vars.get("BookingOffice");
        if (bookingOffice != null) {
            if (bookingOffice instanceof Location) {
                subjectDetails.add("BO=" + ((Location) bookingOffice).getIdentifierValue());
            } else if (bookingOffice instanceof TransactionParty) {
                TransactionParty transactionParty = (TransactionParty) bookingOffice;
                if (StringUtils.isNotEmpty(transactionParty.getPartyName())) {
                    subjectDetails.add("BO=" + transactionParty.getPartyName());
                }
            }
        }
        if (firstMainCarriage != null) {
            String vesselName = firstMainCarriage.getVesselName();
            String conveyanceNumber = firstMainCarriage.getConveyanceNumber();
            if (StringUtils.isNotEmpty(vesselName)) {
                subjectDetails.add("VES=" + vesselName);
            }
            if (StringUtils.isNotEmpty(conveyanceNumber)) {
                subjectDetails.add("VOY=" + conveyanceNumber);
            }
        }
        if (contract instanceof BookingRequestContract) {
            BookingRequestContract requestContract = (BookingRequestContract) contract;
            if (requestContract.getMoveType() != null) {
                subjectDetails.add("MT=" + requestContract.getMoveType().getLabel());
            }
        } else if (contract instanceof ConfirmPendingMessage) {
            ConfirmPendingMessage confirmPendingMessage = (ConfirmPendingMessage) contract;
            if (confirmPendingMessage.getMoveType() != null) {
                subjectDetails.add("MT=" + confirmPendingMessage.getMoveType().getLabel());
            }
        }
        TransactionParty shipperParty = (TransactionParty) vars.get("Shipper");
        if (shipperParty != null && StringUtils.isNotEmpty(shipperParty.getPartyName())) {
            subjectDetails.add("SH=" + shipperParty.getPartyName());
        }
        TransactionParty consigneeParty = (TransactionParty) vars.get("Consignee");
        if (consigneeParty != null && StringUtils.isNotEmpty(consigneeParty.getPartyName())) {
            subjectDetails.add("CN=" + consigneeParty.getPartyName());
        }
        if (bookerParty != null && StringUtils.isNotEmpty(bookerParty.getPartyName())) {
            subjectDetails.add("BP=" + bookerParty.getPartyName());
        }
        TransactionParty forwarderParty = (TransactionParty) vars.get("Forwarder");
        if (forwarderParty != null && StringUtils.isNotEmpty(forwarderParty.getPartyName())) {
            subjectDetails.add("FW=" + forwarderParty.getPartyName());
        }
        TransactionParty notifyParty = (TransactionParty) vars.get("MainNotifyParty");
        if (notifyParty != null && StringUtils.isNotEmpty(notifyParty.getPartyName())) {
            subjectDetails.add("NP=" + notifyParty.getPartyName());
        }
        String subject = subjectDetails.stream().collect(Collectors.joining(", "));
        return StringUtils.abbreviate(subject, MAX_SUBJECT_LENGTH);
    }

    private String getAliasScacOrCompanyId(TransactionParty party) {
        return party.getPartyResolvedAlias() != null ? party.getPartyResolvedAlias() :
            (party.getPartyScac() != null ? party.getPartyScac() : party.getPartyINTTRACompanyId());
    }

    private String getUnlocOrCityName(Location location) {
        return (location.getIdentifierValue() != null
            && location.getIdentifierType() == LocationIdentifierType.UNLOC) ?
            location.getIdentifierValue() : location.getCity();
    }

    private boolean showDangerousGoodsSubject(Map<String, Object> vars) {
        Contract contract = (Contract) vars.get("Contract");
        List<PackageDetails> packageDetails = contract.calcPackageDetails();
        boolean isShipper = !contract.getBookingStateValue().isCarrierStatus();
        return isShipper && packageDetails.stream()
            .map(p -> p.getDangerousGoods())
            .anyMatch(l -> l != null && !l.isEmpty());
    }

    private String getForwardersReferenceNumber(Map<String, Object> vars) {
        String forwardersReferenceNumber = getReferenceValue("FreightForwarderRefNumber", vars);
        forwardersReferenceNumber = Strings.isNullOrEmpty(forwardersReferenceNumber) && vars.get("ReferenceNumberFromRequestAmend") != null ?
            ((EmailReferences) vars.get("ReferenceNumberFromRequestAmend")).getFreightForwarderRefNumber() : forwardersReferenceNumber;
        return forwardersReferenceNumber;
    }

    private String getShipperReferenceNumber(Map<String, Object> vars) {
        String shipperReferenceNumber = getReferenceValue("ShipperReferenceNumber", vars);
        shipperReferenceNumber = Strings.isNullOrEmpty(shipperReferenceNumber) && vars.get("ReferenceNumberFromRequestAmend") != null ?
            ((EmailReferences) vars.get("ReferenceNumberFromRequestAmend")).getShipperReferenceNumber() : shipperReferenceNumber;
        return shipperReferenceNumber;
    }

    private String getReferenceValue(String referenceName, Map<String, Object> vars) {
        List<TransactionReference> referenceList = (List<TransactionReference>) vars.get(referenceName);
        if(referenceList!= null && !referenceList.isEmpty()) {
            return  referenceList.get(0).getReferenceValue();
        }
        return null;
    }
}
