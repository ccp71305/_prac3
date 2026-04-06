package com.inttra.mercury.booking.outbound.email.converter;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.model.BookingControlTotals;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.outbound.diffGenerator.model.TranslatedDiff;
import com.inttra.mercury.booking.util.BookingControlTotalsCalculator;
import com.inttra.mercury.booking.config.BookingEmailConfig;
import org.apache.commons.lang3.StringUtils;

import java.time.Clock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Singleton
public class RequestAmendEmailVariablesConverter {

    private BookingEmailConfig bookingEmailConfig;
    private Clock clock;

    @Inject
    public RequestAmendEmailVariablesConverter(BookingEmailConfig bookingEmailConfig, Clock clock) {
        this.bookingEmailConfig = bookingEmailConfig;
        this.clock = clock;
    }

    public Map<String, Object> convert(BookingRequestContract contract, Channel channel, Integer version, List<TranslatedDiff>  diff,boolean sendTotals) {
        Map<String, Object> vars = new HashMap<>();

        vars.put("sourceEmail", bookingEmailConfig.getSourceEmail());
        vars.put("ProcessedTimeInGMT", VariablesConverterSupport.generateProcessedTime(clock));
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

        HaulagePointsSortUtil.sortHaulagePoints(contract.getEquipments());

        PackageTypeUtil.assignCargoItemNumber(contract.getPackageDetails());

        generateEnumTypeVariables(vars);

        vars.put("ShowTransshipmentDetails", vars.get("RequestedTransshipmentLocation") != null
            && vars.get("ProhibitedTransshipmentLocation") != null);

        vars.put("isChargePresent", isChargePresent(vars));
        vars.put("diff", diff);
        if(contract.getNumberOfSeaWayBills() != null){
            vars.put("NumberOfSeaWayBills", contract.getNumberOfSeaWayBills());
        }
        
        // Calculate booking totals
        if(sendTotals) {
            BookingControlTotals totals = BookingControlTotalsCalculator.calculate(contract);
            vars.put("BookingControlTotals", totals);
        }
        
        return vars;
    }
    
    private void generateEnumTypeVariables(Map<String, Object> vars) {
        BookingRequestContract contract = (BookingRequestContract) vars.get("Contract");

        firstAndLastMainCarriage(vars);

        for (Location location : contract.getTransactionLocations()) {
            if (location.getLocationType() != null) {
                vars.put(location.getLocationType().name(), location);
            }
        }

        // convert reference to a map of list in case reference contains multiple values
        contract.getReferences().stream().filter(f -> f.getReferenceType() != null)
                .collect(Collectors.toMap(BRReference::getReferenceType, // key mapper
                reference -> {
                	// value mapper
                	ArrayList<BRReference> val = new ArrayList<BRReference>(); 
                	if (StringUtils.isNotEmpty(reference.getReferenceValue())) {
                		val.add(reference);
                    }
                	return val;
                },
                (r1, r2) -> {  // merge if key is same
                    r1.addAll(r2);
                    return r1;
                })
        ).forEach((referenceName, referenceValues) -> {
            if (!referenceValues.isEmpty()) {
                vars.put(referenceName.name(), referenceValues);
            }
        });

        vars.put("ShowMultiReferencesBlock", showMultiReferencesBlock(vars));
    }

    private boolean showMultiReferencesBlock(Map<String, Object> vars) {
        return vars.get("ContractPartyReferenceNumber") != null || vars.get("BillOfLadingNumber") != null
            || vars.get("ConsigneeReferenceNumber") != null || vars.get("FreightForwarderRefNumber") != null
            || vars.get("ShipperReferenceNumber") != null || vars.get("PurchaseOrderNumber") != null
            || vars.get("VehicleIdentificationNumber") != null;
    }

    private void firstAndLastMainCarriage(Map<String, Object> vars) {
        BookingRequestContract contract = (BookingRequestContract) vars.get("Contract");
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
