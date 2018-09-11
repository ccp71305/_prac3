package com.inttra.mercury.booking.outbound.email.converter;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.model.Party;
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
public class RequestAmendEmailVariablesConverter {

    private EmailSenderConfig emailSenderConfig;

    @Inject
    public RequestAmendEmailVariablesConverter(EmailSenderConfig emailSenderConfig) {
        this.emailSenderConfig = emailSenderConfig;
    }

    public Map<String, Object> convert(BookingRequestContract contract, Channel channel, Integer version, Party resolvedCarrier) {
        Map<String, Object> vars = new HashMap<>();

        vars.put("sourceEmail", emailSenderConfig.getSourceEmail());
        vars.put("ProcessedTimeInGMT", generateProcessedTime());
        vars.put("Contract", contract);
        vars.put("Channel", channel);
        vars.put("transactionContact", contract.getTransactionContact());
        vars.put("ShowCustomerPreference", contract.isPerContainerReleaseFlag()
            || (contract.getComplianceDetails() != null && StringUtils.isNotEmpty(contract.getComplianceDetails().getFilerID()))
        );


        vars.put("Version", version);
        vars.put("SubjectTitle", contract.getBookingStateValue().getEmailSubject());

        for (TransactionParty party : contract.getParties()) {
            vars.put(party.getPartyRole(), party);
        }

        //Brand Swap : Override with the resolved carrier from booking.java
        vars.put(PartyRole.Carrier.name(), resolvedCarrier);

        generateEnumTypeVariables(vars);

        vars.put("ShowTransshipmentDetails", vars.get("RequestedTransshipmentLocation") != null
            && vars.get("ProhibitedTransshipmentLocation") != null);

        vars.put("isChargePresent", isChargePresent(vars));
        return vars;
    }
    
    private void generateEnumTypeVariables(Map<String, Object> vars) {
        BookingRequestContract contract = (BookingRequestContract) vars.get("Contract");

        firstAndLastMainCarriage(vars);

        for (Location location : contract.getTransactionLocations()) {
            vars.put(location.getLocationType().name(), location);
        }

        // convert reference to a map of list in case reference contains multiple values
        contract.getReferences().stream()
            .collect(Collectors.toMap(
                reference -> reference.getReferenceType(), // key mapper
                reference -> new ArrayList<BRReference>() {{ // value mapper
                    if (org.apache.commons.lang.StringUtils.isNotEmpty(reference.getReferenceValue())) {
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
                    vars.put(referenceName.name(), referenceValues);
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
            || vars.get("VehicleIdentificationNumber") != null;
    }

    private void firstAndLastMainCarriage(Map<String, Object> vars) {
        BookingRequestContract contract = (BookingRequestContract) vars.get("Contract");
        List<Leg> mainCarriages = contract.getTransportLegs().stream()
            .filter(l -> l.getStage() == TransportStageType.MainCarriage)
            .collect(Collectors.toList());

        if (!mainCarriages.isEmpty()) {
            vars.put("FirstMainCarriage", mainCarriages.get(0));
            vars.put("LastMainCarriage", mainCarriages.get(mainCarriages.size() - 1));
        }
    }

    private Boolean isChargePresent(Map<String, Object> vars) {
        BookingRequestContract contract = (BookingRequestContract) vars.get("Contract");
        for (TransactionParty party : contract.getTransactionParties()) {
            if (party.getCharges() != null && !party.getCharges().isEmpty()) {
                return true;
            }
        }
        return false;
    }
}
