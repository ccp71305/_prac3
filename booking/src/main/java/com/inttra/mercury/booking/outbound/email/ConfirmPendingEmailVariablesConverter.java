package com.inttra.mercury.booking.outbound.email;

import com.google.inject.Inject;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.outbound.services.EmailReferences;
import com.inttra.mercury.email.module.EmailSenderConfig;
import org.apache.commons.lang.StringUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.stream.Collectors;

public class ConfirmPendingEmailVariablesConverter {

    private EmailSenderConfig emailSenderConfig;

    @Inject
    public ConfirmPendingEmailVariablesConverter(EmailSenderConfig emailSenderConfig) {
        this.emailSenderConfig = emailSenderConfig;
    }

    public Map<String, Object> convert(ConfirmPendingMessage contract,
                                       Channel channel,
                                       EmailReferences referenceNumberFromRequestAmend,
                                       String originalInttraReferenceNumber,
                                       String originalCarrierReferenceNumber,
                                       Integer version) {
        Map<String, Object> vars = new HashMap<>();

        vars.put("sourceEmail", emailSenderConfig.getSourceEmail());
        vars.put("ProcessedTimeInGMT", generateProcessedTime());
        vars.put("Contract", contract);
        vars.put("Channel", channel);
        vars.put("ReferenceNumberFromRequestAmend", referenceNumberFromRequestAmend);
        vars.put("transactionContact", contract.getTransactionContact());
        vars.put("OriginalInttraReferenceNumber", originalInttraReferenceNumber);
        vars.put("OriginalCarrierReferenceNumber", originalCarrierReferenceNumber);
        vars.put("Version", version);

        if (contract.getSplit() != null && contract.isSplit()) {
            if (contract.getBookingState() == BookingState.CONFIRM) {
                vars.put("SubjectTitle", "Your Split Booking Confirmed");
            } else if (contract.getBookingState() == BookingState.PENDING) {
                vars.put("SubjectTitle", "Your Split Booking is Pending");
            }
        } else {
            vars.put("SubjectTitle", contract.getBookingStateValue().getEmailSubject());
        }

        for (TransactionParty party : contract.getParties()) {
            vars.put(party.getPartyRole(), party);
        }

        generateEnumTypeVariables(vars);

        return vars;
    }

    private void generateEnumTypeVariables(Map<String, Object> vars) {
        ConfirmPendingMessage contract = (ConfirmPendingMessage) vars.get("Contract");

        firstAndLastMainCarriage(vars);

        // convert reference to a map of list in case reference contains multiple values
        contract.getReferences().stream()
            .collect(Collectors.toMap(
                reference -> reference.getReferenceType(), // key mapper
                reference -> new ArrayList<BCReference>() {{ // value mapper
                    if (StringUtils.isNotEmpty(reference.getReferenceValue())) {
                        add(reference);
                    }
                }},
                (r1, r2) -> {  // merge if key is same
                    r1.addAll(r2);
                    return r1;
                })
            )
            .forEach((referenceName, referenceValues) -> {
                if (!referenceValues.isEmpty()) {
                    vars.put(referenceName, referenceValues);
                }
            });

        vars.put("ShowMultiReferencesBlock", showMultiReferencesBlock(vars));
    }

    public String generateProcessedTime() {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("EEEE, MMM dd, yyyy 'at' HH:mm z");
        simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
        return simpleDateFormat.format(System.currentTimeMillis());
    }

    private boolean showMultiReferencesBlock(Map<String, Object> vars) {
        return vars.get("ContractPartyReferenceNumber") != null || vars.get("BillOfLadingNumber") != null
            || vars.get("ConsigneeReferenceNumber") != null || vars.get("FreightForwarderRefNumber") != null
            || vars.get("ShipperReferenceNumber") != null || vars.get("PurchaseOrderNumber") != null
            || vars.get("VehicleIdentificationNumber") != null || vars.get("LocalBookingNumber") != null;
    }

    private void firstAndLastMainCarriage(Map<String, Object> vars) {
        ConfirmPendingMessage contract = (ConfirmPendingMessage) vars.get("Contract");
        List<Leg> mainCarriages = contract.getTransportLegs().stream()
            .filter(l -> l.getStage() == TransportStageType.MainCarriage)
            .collect(Collectors.toList());

        if (!mainCarriages.isEmpty()) {
            vars.put("FirstMainCarriage", mainCarriages.get(0));
            vars.put("LastMainCarriage", mainCarriages.get(mainCarriages.size() - 1));
        }
    }
}
