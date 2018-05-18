package com.inttra.mercury.booking.outbound.email;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.networkservices.format.model.Format;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfile;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.email.module.EmailSenderConfig;
import org.apache.commons.lang3.StringUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;
import java.util.stream.Collectors;

@Singleton
public class RequestEmailVariablesConverter {

    private EmailSenderConfig emailSenderConfig;

    @Inject
    public RequestEmailVariablesConverter(BookingConfig bookingConfig) {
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

        return vars;
    }

    public Map<String, Object> convert(MetaData metaData, Format format, IntegrationProfile profile, Map<String, Object> vars) {

        vars.put("rootWorkflowId", metaData.getRootWorkflowId());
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

    public String generateProcessedTime() {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("EEEE, MMM dd, yyyy 'at' HH:mm z");
        simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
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
