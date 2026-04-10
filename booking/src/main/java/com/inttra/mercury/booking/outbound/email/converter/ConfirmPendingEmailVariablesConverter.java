package com.inttra.mercury.booking.outbound.email.converter;

import com.google.inject.Inject;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.model.BookingControlTotals;
import com.inttra.mercury.booking.util.BookingControlTotalsCalculator;
import com.inttra.mercury.booking.config.BookingEmailConfig;

import java.time.Clock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;

public class ConfirmPendingEmailVariablesConverter {

    private BookingEmailConfig bookingEmailConfig;
    private Clock clock;

    @Inject
    public ConfirmPendingEmailVariablesConverter(BookingEmailConfig bookingEmailConfig, Clock clock) {
        this.bookingEmailConfig = bookingEmailConfig;
        this.clock = clock;
    }

    public Map<String, Object> convert(ConfirmPendingMessage contract,
                                       Channel channel,
                                       String originalInttraReferenceNumber,
                                       Integer version,boolean sendTotals) {
        Map<String, Object> vars = new HashMap<>();

        vars.put("sourceEmail", bookingEmailConfig.getSourceEmail());
        vars.put("ProcessedTimeInGMT", VariablesConverterSupport.generateProcessedTime(clock));
        vars.put("Contract", contract);
        vars.put("Channel", channel);
        vars.put("transactionContact", contract.getTransactionContact());
        vars.put("OriginalInttraReferenceNumber", originalInttraReferenceNumber);
        vars.put("Version", version);

        if (contract.isSplit()) {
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

        HaulagePointsSortUtil.sortHaulagePoints(contract.getEquipments());

        generateEnumTypeVariables(vars);

        // Calculate booking control totals
        if(sendTotals) {
            BookingControlTotals totals = BookingControlTotalsCalculator.calculate(contract);
            vars.put("BookingControlTotals", totals);
        }

        return vars;
    }

    private void generateEnumTypeVariables(Map<String, Object> vars) {
        ConfirmPendingMessage contract = (ConfirmPendingMessage) vars.get("Contract");

        firstAndLastMainCarriage(vars);

        // convert reference to a map of list in case reference contains multiple values
        contract.getReferences().stream()
                .filter(bcReference -> bcReference.getReferenceType() != null)
                .collect(Collectors.toMap(
                reference -> reference.getReferenceType().name(), // key mapper
                reference -> {
                	ArrayList<BCReference> val = new ArrayList<BCReference>();
                    if (StringUtils.isNotEmpty(reference.getReferenceValue())) {
                        val.add(reference);
                    }
                    return val;
                },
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

    private boolean showMultiReferencesBlock(Map<String, Object> vars) {
        return vars.get("ContractPartyReferenceNumber") != null || vars.get("BillOfLadingNumber") != null
            || vars.get("ConsigneeReferenceNumber") != null || vars.get("FreightForwarderRefNumber") != null
            || vars.get("ShipperReferenceNumber") != null || vars.get("PurchaseOrderNumber") != null
            || vars.get("VehicleIdentificationNumber") != null || vars.get("LocalBookingNumber") != null
                || vars.get("HouseBillOfLadingNumber") != null;
    }

    private void firstAndLastMainCarriage(Map<String, Object> vars) {
        ConfirmPendingMessage contract = (ConfirmPendingMessage) vars.get("Contract");
        if(contract.getTransportLegs() != null && !contract.getTransportLegs().isEmpty()) {
            List<Leg> mainCarriages = contract.getTransportLegs().stream()
                    .filter(l -> l.getStage() == TransportStageType.MainCarriage)
                    .collect(Collectors.toList());

            if (!mainCarriages.isEmpty()) {
                vars.put("FirstMainCarriage", mainCarriages.get(0));
                vars.put("LastMainCarriage", mainCarriages.get(mainCarriages.size() - 1));
            }
        }
    }
}
