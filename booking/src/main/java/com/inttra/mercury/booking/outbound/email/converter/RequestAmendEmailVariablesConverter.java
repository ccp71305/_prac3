package com.inttra.mercury.booking.outbound.email.converter;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.ManifestFiler;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.outbound.diffGenerator.model.TranslatedDiff;
import com.inttra.mercury.email.module.EmailSenderConfig;
import org.apache.commons.lang3.StringUtils;

import java.time.Clock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Singleton
public class RequestAmendEmailVariablesConverter {

    private EmailSenderConfig emailSenderConfig;
    private Clock clock;

    @Inject
    public RequestAmendEmailVariablesConverter(EmailSenderConfig emailSenderConfig, Clock clock) {
        this.emailSenderConfig = emailSenderConfig;
        this.clock = clock;
    }
    
    private boolean getComplianceDetails(BookingRequestContract contract){
        List<ManifestFiler> complianceDetails = contract.getComplianceDetails();
        Optional<String> filerId;
        if(complianceDetails != null && !complianceDetails.isEmpty()){
            // There can be only 2 segments with 'CCI' Text Subject Code Qualifer, either 'AMS' or 'NVO' 
            // as Free Text Value Code. Of this the filer Id will have value only when the Free Text Value code is 'NVO' 
            // and will correspond to SCAC code of the NVO. 
            
            filerId = complianceDetails.stream().map(mf -> mf.getFilerID()).filter(Objects::nonNull).findFirst();
            return filerId.isPresent();
        }else{
            return false;
        }
    }

    public Map<String, Object> convert(BookingRequestContract contract, Channel channel, Integer version, List<TranslatedDiff>  diff) {
        Map<String, Object> vars = new HashMap<>();

        vars.put("sourceEmail", emailSenderConfig.getSourceEmail());
        vars.put("ProcessedTimeInGMT", VariablesConverterSupport.generateProcessedTime(clock));
        vars.put("Contract", contract);
        vars.put("Channel", channel);
        vars.put("transactionContact", contract.getTransactionContact());        
        vars.put("ShowCustomerPreference", contract.isPerContainerReleaseFlag() || getComplianceDetails(contract));


        vars.put("Version", version);
        vars.put("SubjectTitle", contract.getBookingStateValue().getEmailSubject());

        for (TransactionParty party : contract.getParties()) {
            vars.put(party.getPartyRole(), party);
        }

        HaulagePointsSortUtil.sortHaulagePoints(contract.getEquipments());

        generateEnumTypeVariables(vars);

        vars.put("ShowTransshipmentDetails", vars.get("RequestedTransshipmentLocation") != null
            && vars.get("ProhibitedTransshipmentLocation") != null);

        vars.put("isChargePresent", isChargePresent(vars));
        vars.put("diff", diff);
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
                	if (org.apache.commons.lang.StringUtils.isNotEmpty(reference.getReferenceValue())) {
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
