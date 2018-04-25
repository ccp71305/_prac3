package com.inttra.mercury.booking.outbound.email;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.email.module.EmailSenderConfig;
import org.apache.commons.lang3.StringUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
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
        return vars;
    }

    public String generateProcessedTime() {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("EEEE, MMM dd, yyyy 'at' HH:mm z");
        simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
        // TODO: need to confirm with prod which date should use
        return simpleDateFormat.format(System.currentTimeMillis());
    }


}
