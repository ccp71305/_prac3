package com.inttra.mercury.booking.outbound.email;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MoveType;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.networkservices.format.model.Format;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfile;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.email.module.EmailSenderConfig;
import org.apache.commons.lang3.StringUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.stream.Collectors;

@Singleton
public class EmailVariablesConverter {

    private static int MAX_SUBJECT_LENGTH = 256;

    private EmailSenderConfig emailSenderConfig;

    @Inject
    public EmailVariablesConverter(BookingConfig bookingConfig) {
        this.emailSenderConfig = bookingConfig.getEmailSenderConfig();
    }

    public Map<String, Object> convert(BookingRequestContract contract) {
        Map<String, Object> vars = new HashMap<>();

        vars.put("sourceEmail", emailSenderConfig.getSourceEmail());
        vars.put("ProcessedTimeInGMT", generateProcessedTime());
        vars.put("Contract", contract);
        vars.put("transactionContact", contract.getTransactionContact());
        vars.put("ShowCustomerPreference", contract.isPerContainerReleaseFlag()
            || (contract.getComplianceDetails() != null && StringUtils.isNotEmpty(contract.getComplianceDetails().getFilerID()))
        );

        for (TransactionParty party : contract.getParties()) {
            vars.put(party.getPartyRole(), party);
        }

        generateEnumTypeVariables(vars);
        generateSubjectVariables(vars);

        return vars;
    }

    public Map<String, Object> convert(ConfirmPendingMessage contract) {
        Map<String, Object> vars = new HashMap<>();

        vars.put("sourceEmail", emailSenderConfig.getSourceEmail());
        vars.put("ProcessedTimeInGMT", generateProcessedTime());
        vars.put("Contract", contract);
        vars.put("transactionContact", contract.getTransactionContact());

        for (TransactionParty party : contract.getParties()) {
            vars.put(party.getPartyRole(), party);
        }
        return vars;
    }

    public Map<String, Object> convert(MetaData metaData, Format format, IntegrationProfile profile, Map<String, Object> vars) {

        vars.put("ediId", metaData.getProjections().get(MetaData.Projection.EDIID));
        vars.put("ftpId", metaData.getProjections().get(MetaData.Projection.MFT_ID));
        vars.put("interchangeControlNumber", metaData.getProjections().get(MetaData.Projection.INTERCHANGE_CONTROL_REFERENCENUMBER));
        vars.put("fileName", metaData.getFileName());

        if (format != null) {
            vars.put("format", format.getDescription());
        }

        if (profile != null) {
            vars.put("ediName", profile.getName());
        }

        return vars;
    }


    private void generateEnumTypeVariables(Map<String, Object> vars) {
        BookingRequestContract contract = (BookingRequestContract) vars.get("Contract");

        for (Leg leg : contract.getTransportLegs()) {
            vars.put(leg.getStage().name(), leg);
        }
        for (Location location : contract.getTransactionLocations()) {
            vars.put(location.getLocationType().name(), location);
        }

        // convert reference to a map of list in case reference contains multiple values
        contract.getReferences().stream()
            .collect(Collectors.toMap(
                r -> r.getReferenceType().name(), // key mapper
                r -> new ArrayList<BRReference>() {{ // value mapper
                    add(r);
                }},
                (r1, r2) -> {  // merge if key is same
                    r1.addAll(r2);
                    return r1;
                })
            )
            .forEach(vars::put);

        vars.put("ShowMultiReferencesBlock", showMultiReferencesBlock(vars));
    }

    @SuppressWarnings("unchecked")
    private void generateSubjectVariables(Map<String, Object> vars) {
        BookingRequestContract contract = (BookingRequestContract) vars.get("Contract");
        List<String> subjectDetails = new ArrayList<>();
        subjectDetails.add("Booking Request");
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
        List<BRReference> carrierBookingNumber = (List<BRReference>) vars.get("BookingNumber");
        if (carrierBookingNumber != null && carrierBookingNumber.size() == 1) {
            subjectDetails.add("BN=" + carrierBookingNumber.get(0).getReferenceValue());
        }
        List<BRReference> billOfLadingNumbers = (List<BRReference>) vars.get("BillOfLadingNumber");
        if (billOfLadingNumbers != null && billOfLadingNumbers.size() == 1) {
            subjectDetails.add("BM=" + billOfLadingNumbers.get(0).getReferenceValue());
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
                subjectDetails.add("BO=" + ((TransactionParty) bookingOffice).getPartyScac());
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
        if (contract.getMoveType() != null) {
            if (contract.getMoveType() == MoveType.DoorToDoor) {
                subjectDetails.add("MT=DD");
            } else if (contract.getMoveType() == MoveType.DoorToPort) {
                subjectDetails.add("MT=DP");
            } else if (contract.getMoveType() == MoveType.PortToDoor) {
                subjectDetails.add("MT=PD");
            } else if (contract.getMoveType() == MoveType.PortToPort) {
                subjectDetails.add("MT=PP");
            }
        }

        // show the first shipper reference number
        List<BRReference> shipperReferenceNumber = (List<BRReference>) vars.get("ShipperReferenceNumber");
        if (shipperReferenceNumber != null && shipperReferenceNumber.size() > 0) {
            subjectDetails.add("SN=" + shipperReferenceNumber.get(0).getReferenceValue());
        }
        List<BRReference> forwardReferenceNumber = (List<BRReference>) vars.get("FreightForwarderRefNumber");
        if (forwardReferenceNumber != null && forwardReferenceNumber.size() > 0) {
            subjectDetails.add("FN=" + forwardReferenceNumber.get(0).getReferenceValue());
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

        String subject = subjectDetails.stream().collect(Collectors.joining(", "));
        vars.put("Subject", StringUtils.abbreviate(subject, MAX_SUBJECT_LENGTH));
    }


    public String generateProcessedTime() {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("EEEE, MMM dd, yyyy 'at' HH:mm z");
        simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
        // TODO: need to confirm with prod which date should use
        return simpleDateFormat.format(System.currentTimeMillis());
    }

    private String getAliasScacOrCompanyId(TransactionParty party) {
        String displayValue = party.getPartyResolvedAlias() != null ? party.getPartyResolvedAlias() :
            (party.getPartyScac() != null ? party.getPartyScac() :
                (party.getPartyINTTRACompanyId() != null ? party.getPartyINTTRACompanyId() : null));
        return displayValue;
    }

    private boolean showMultiReferencesBlock(Map<String, Object> vars) {
        return vars.get("ContractPartyReferenceNumber") != null || vars.get("BillOfLadingNumber") != null
            || vars.get("ConsigneeReferenceNumber") != null || vars.get("FreightForwarderRefNumber") != null
            || vars.get("ShipperReferenceNumber") != null || vars.get("PurchaseOrderNumber") != null
            || vars.get("VehicleIdentificationNumber") != null;
    }
}
