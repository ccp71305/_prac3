package com.inttra.mercury.booking.outbound.email;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.outbound.services.EmailReferences;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

class SubjectLineGenerator {

    private static int MAX_SUBJECT_LENGTH = 256;

    @SuppressWarnings("unchecked")
    public void populateSubject(Map<String, Object> vars) {
        List<String> subjectDetails = new ArrayList<>();

        Contract contract = (Contract) vars.get("Contract");
        if (contract instanceof BookingRequestContract) {
            subjectDetails.add("Booking Request");
        } else if (contract instanceof ConfirmPendingMessage) {
            subjectDetails.add("Your Booking Confirmed");
        }

        // Common labels
        subjectDetails.addAll(generateCommonLabels(vars));

        // Type specific labels
        if (contract instanceof BookingRequestContract) {
            subjectDetails.addAll(generateRequestSubjectLabels(vars));
        } else if (contract instanceof ConfirmPendingMessage) {
            subjectDetails.addAll(generatePendingConfirmSubjectLabels(vars));
        }

        String subject = subjectDetails.stream().collect(Collectors.joining(", "));
        vars.put("Subject", StringUtils.abbreviate(subject, MAX_SUBJECT_LENGTH));
    }

    @SuppressWarnings("unchecked")
    private List<String> generateRequestSubjectLabels(Map<String, Object> vars) {
        List<String> subjectDetails = new ArrayList<>();

        BookingRequestContract requestContract = (BookingRequestContract) vars.get("Contract");
        if (requestContract.getMoveType() != null) {
            subjectDetails.add("MT=" + requestContract.getMoveType().getLabel());
        }

        List<BRReference> carrierBookingNumber = (List<BRReference>) vars.get("BookingNumber");
        if (carrierBookingNumber != null && carrierBookingNumber.size() == 1) {
            subjectDetails.add("BN=" + carrierBookingNumber.get(0).getReferenceValue());
        }
        List<BRReference> billOfLadingNumbers = (List<BRReference>) vars.get("BillOfLadingNumber");
        if (billOfLadingNumbers != null && billOfLadingNumbers.size() == 1) {
            subjectDetails.add("BM=" + billOfLadingNumbers.get(0).getReferenceValue());
        }

        if (requestContract.getShipmentId() != null) {
            subjectDetails.add("SID=" + requestContract.getShipmentId());
        }
        List<BRReference> shipperReferenceNumber = (List<BRReference>) vars.get("ShipperReferenceNumber");
        if (shipperReferenceNumber != null && shipperReferenceNumber.size() > 0) {
            subjectDetails.add("SR=" + shipperReferenceNumber.get(0).getReferenceValue());
        }
        List<BRReference> forwardReferenceNumber = (List<BRReference>) vars.get("FreightForwarderRefNumber");
        if (forwardReferenceNumber != null && forwardReferenceNumber.size() > 0) {
            subjectDetails.add("FFR=" + forwardReferenceNumber.get(0).getReferenceValue());
        }
        return subjectDetails;
    }

    @SuppressWarnings("unchecked")
    private List<String> generatePendingConfirmSubjectLabels(Map<String, Object> vars) {
        List<String> subjectDetails = new ArrayList<>();

        ConfirmPendingMessage confirmPendingMessage = (ConfirmPendingMessage) vars.get("Contract");
        if (confirmPendingMessage.getMoveType() != null) {
            subjectDetails.add("MT=" + confirmPendingMessage.getMoveType().getLabel());
        }

        List<BCReference> carrierBookingNumber = (List<BCReference>) vars.get("BookingNumber");
        if (carrierBookingNumber != null && carrierBookingNumber.size() == 1) {
            subjectDetails.add("BN=" + carrierBookingNumber.get(0).getReferenceValue());
        }
        List<BCReference> billOfLadingNumbers = (List<BCReference>) vars.get("BillOfLadingNumber");
        if (billOfLadingNumbers != null && billOfLadingNumbers.size() == 1) {
            subjectDetails.add("BM=" + billOfLadingNumbers.get(0).getReferenceValue());
        }

        // References values for SID, SR and FFR must be promoted from latest customer version if available.
        EmailReferences referenceNumberFromRequest = (EmailReferences) vars.get("ReferenceNumberFromRequest");
        if (referenceNumberFromRequest != null) {
            if (referenceNumberFromRequest.getShipmentID() != null) {
                subjectDetails.add("SID=" + referenceNumberFromRequest.getShipmentID());
            }
            if (referenceNumberFromRequest.getShipperReferenceNumber() != null) {
                subjectDetails.add("SR=" + referenceNumberFromRequest.getShipperReferenceNumber());
            }
            if (referenceNumberFromRequest.getFreightForwarderRefNumber() != null) {
                subjectDetails.add("FFR=" + referenceNumberFromRequest.getFreightForwarderRefNumber());
            }
        }
        return subjectDetails;
    }

    private List<String> generateCommonLabels(Map<String, Object> vars) {
        List<String> subjectDetails = new ArrayList<>();
        Contract contract = (Contract) vars.get("Contract");
        subjectDetails.add("IR=" + contract.getInttraReference());
        subjectDetails.add("REV=1");
        TransactionParty carrierParty = (TransactionParty) vars.get("Carrier");
        if (carrierParty != null) {
            // Display alias or scac or company id
            String carr = getAliasScacOrCompanyId(carrierParty);
            if (carr != null) {
                subjectDetails.add("CARR=" + carr);
            }
        }

        TransactionParty bookerParty = (TransactionParty) vars.get("Booker");
        if (bookerParty != null) {
            String displayValue = getAliasScacOrCompanyId(bookerParty);
            if (displayValue != null) {
                subjectDetails.add("BPC=" + displayValue);
            }
        }

        Location placeOfReceipt = (Location) vars.get("PlaceOfReceipt");
        if (placeOfReceipt != null) {
            subjectDetails.add("PLR=" + placeOfReceipt.getIdentifierValue());
        }
        Location placeOfDelivery = (Location) vars.get("PlaceOfDelivery");
        if (placeOfDelivery != null) {
            subjectDetails.add("PLD=" + placeOfDelivery.getIdentifierValue());
        }
        Leg mainCarriage = (Leg) vars.get("MainCarriage");
        if (mainCarriage != null) {
            Location startLocation = mainCarriage.getStartLocation();
            Location endLocation = mainCarriage.getEndLocation();
            if (startLocation != null) {
                subjectDetails.add("POL=" + startLocation.getIdentifierValue());
            }
            if (endLocation != null) {
                subjectDetails.add("POD=" + endLocation.getIdentifierValue());
            }
        }

        Object bookingOffice = vars.get("BookingOffice");
        if (bookingOffice != null) {
            if (bookingOffice instanceof Location) {
                subjectDetails.add("BO=" + ((Location) bookingOffice).getIdentifierValue());
            } else if (bookingOffice instanceof TransactionParty) {
                subjectDetails.add("BO=" + ((TransactionParty) bookingOffice).getPartyName());
            }
        }
        if (mainCarriage != null) {
            String vesselName = mainCarriage.getVesselName();
            String conveyanceNumber = mainCarriage.getConveyanceNumber();
            if (vesselName != null) {
                subjectDetails.add("VES=" + vesselName);
            }
            if (conveyanceNumber != null) {
                subjectDetails.add("VOY=" + conveyanceNumber);
            }
        }

        TransactionParty shipperParty = (TransactionParty) vars.get("Shipper");
        if (shipperParty != null) {
            String displayValue = getAliasScacOrCompanyId(shipperParty);
            if (displayValue != null) {
                subjectDetails.add("SH=" + shipperParty.getPartyName());
            }
        }
        TransactionParty consigneeParty = (TransactionParty) vars.get("Consignee");
        if (consigneeParty != null) {
            subjectDetails.add("CN=" + consigneeParty.getPartyName());
        }
        if (bookerParty != null) {
            subjectDetails.add("BP=" + bookerParty.getPartyName());
        }
        TransactionParty forwarderParty = (TransactionParty) vars.get("Forwarder");
        if (forwarderParty != null) {
            subjectDetails.add("FW=" + forwarderParty.getPartyName());
        }

        TransactionParty notifyParty = (TransactionParty) vars.get("MainNotifyParty");
        if (notifyParty != null) {
            subjectDetails.add("NP=" + notifyParty.getPartyName());
        }
        return subjectDetails;
    }

    private String getAliasScacOrCompanyId(TransactionParty party) {
        return party.getPartyResolvedAlias() != null ? party.getPartyResolvedAlias() :
            (party.getPartyScac() != null ? party.getPartyScac() : party.getPartyINTTRACompanyId());
    }

}
