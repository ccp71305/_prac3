package com.inttra.mercury.booking.outbound.email;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MoveType;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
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
        vars.put("ShowCustomerPreference", contract.isPerContainerReleaseFlag()
            || (contract.getComplianceDetails() != null && StringUtils.isNotEmpty(contract.getComplianceDetails().getFilerID()))
        );
        for (TransactionParty party : contract.getParties()) {
            vars.put(party.getPartyRole(), party);
        }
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
            .forEach((k, v) -> vars.put(k, v));

        generateSubjectVariables(vars);

        return vars;
    }

    private void generateSubjectVariables(Map<String, Object> vars) {
        BookingRequestContract contract = (BookingRequestContract) vars.get("Contract");

        List<BRReference> carrierBookingNumber = (List<BRReference>) vars.get("BookingNumber");
        if (carrierBookingNumber != null && carrierBookingNumber.size() == 1) {
            vars.put("BN", carrierBookingNumber.get(0).getReferenceValue());
        }
        List<BRReference> billOfLadingNumbers = (List<BRReference>) vars.get("BillOfLadingNumber");
        if (billOfLadingNumbers != null && billOfLadingNumbers.size() == 1) {
            vars.put("BM", billOfLadingNumbers.get(0).getReferenceValue());
        }
//CARR=	[alias or SCAC]	M	35	Subscriber owned alias if available, else display the Carrier SCAC. If Carrier SCAC is also not available, then display the INTTRA Company ID of the Carrier.
//BPC=	[alias or INTTRA co id]	M	35	Booker Party Code, display alias owned by the subscriber, if present. if alias is not present then display INTTRA Company ID.
//POL=	[UNLOC or city name]	O	35	UNLOC if present, else city name. Only POL (start location) from 1st main carriage is to be displayed.
//POD=	[UNLOC or city name]	O	35	UNLOC if present, else city name. Only POD  (end location) from the last main carriage is to be displayed.
        if (contract != null && contract.getMoveType() != null) {
            if (contract.getMoveType() == MoveType.DoorToDoor) {
                vars.put("MT", "DD");
            } else if (contract.getMoveType() == MoveType.DoorToPort) {
                vars.put("MT", "DP");
            } else if (contract.getMoveType() == MoveType.PortToDoor) {
                vars.put("MT", "PD");
            } else if (contract.getMoveType() == MoveType.PortToPort) {
                vars.put("MT", "PP");
            }
        }

        // show the first shipper reference number
        List<BRReference> shipperReferenceNumber = (List<BRReference>) vars.get("ShipperReferenceNumber");
        if (shipperReferenceNumber != null && shipperReferenceNumber.size() > 0) {
            vars.put("SN", shipperReferenceNumber.get(0).getReferenceValue());
        }
        List<BRReference> forwardReferenceNumber = (List<BRReference>) vars.get("FFReferenceNumber");
        if (forwardReferenceNumber != null && forwardReferenceNumber.size() > 0) {
            vars.put("FN", forwardReferenceNumber.get(0).getReferenceValue());
        }
//SH=	[shipper party name]	C	35	Display first 35 characters of Shipper Name. If party is coded and company name is not available then resolve registered company name. If company name text is provided, then display company name text provided in the transaction whether party is coded or not.
        TransactionParty shipperParty = (TransactionParty) vars.get("Shipper");
        if (shipperParty != null) {
            vars.put("SH", shipperParty.getPartyName());
        }
//CN=	[consignee party name]	O	35	Display first 35 characters of Name. Consignee Party Name, if party is coded and company name is not available then resolve registered company name. If company name text is provided, then display company name text provided in the transaction whether party is coded or not.
        TransactionParty consigneeParty = (TransactionParty) vars.get("Consignee");
        if (consigneeParty != null) {
            vars.put("CN", consigneeParty.getPartyName());
        }
//BP=	[booker party name]	M	35
//Display first 35 characters of name. Booking Party Name, if party is coded and company name is not available then resolve registered company name. If company name text is provided, then display company name text provided in the transaction whether party is coded or not.
        TransactionParty bookerParty = (TransactionParty) vars.get("Booker");
        if (bookerParty != null) {
            vars.put("BP", bookerParty.getPartyName());
        }
//FW=	[forwarder party name]	C	35	Display first 35 characters of name. If party is coded and company name is not available then resolve registered company name. If company name text is provided, then display company name text provided in the transaction whether party is coded or not.
        TransactionParty forwarderParty = (TransactionParty) vars.get("Forwarder");
        if (forwarderParty != null) {
            vars.put("FW", forwarderParty.getPartyName());
        }
//NP=	[notify party name]	O	35	Display first 35 characters of name. Notify Party Name, if party is coded and company name is not available then resolve registered company name. If company name text is provided, then display company name text provided in the transaction whether party is coded or not.
        TransactionParty notifyParty = (TransactionParty) vars.get("MainNotifyParty");
        if (notifyParty != null) {
            vars.put("NP", notifyParty.getPartyName());
        }
    }

    public String generateProcessedTime() {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("EEEE, MMM dd, yyyy 'at' HH:mm z");
        simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
        // TODO: need to confirm with prod which date should use
        return simpleDateFormat.format(System.currentTimeMillis());
    }


}
