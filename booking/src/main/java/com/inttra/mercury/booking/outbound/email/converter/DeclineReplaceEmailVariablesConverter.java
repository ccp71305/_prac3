package com.inttra.mercury.booking.outbound.email.converter;

import com.google.inject.Inject;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.config.BookingEmailConfig;
import org.apache.commons.lang3.StringUtils;

import java.time.Clock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class DeclineReplaceEmailVariablesConverter {
    private BookingEmailConfig bookingEmailConfig;
    private Clock clock;

    @Inject
    public DeclineReplaceEmailVariablesConverter(BookingEmailConfig bookingEmailConfig, Clock clock) {
        this.bookingEmailConfig = bookingEmailConfig;
        this.clock = clock;
    }

    public Map<String, Object> convert(DeclineReplaceMessage contract,
                                       Channel channel,
                                       Integer version) {
        Map<String, Object> vars = new HashMap<>();

        vars.put("sourceEmail", bookingEmailConfig.getSourceEmail());
        vars.put("ProcessedTimeInGMT", VariablesConverterSupport.generateProcessedTime(clock));
        vars.put("Contract", contract);
        vars.put("Channel", channel);
        vars.put("transactionContact", contract.getTransactionContact());
        vars.put("Version", version);
        vars.put("SubjectTitle", contract.getBookingStateValue().getEmailSubject());

        for (TransactionParty party : contract.getParties()) {
            vars.put(party.getPartyRole(), party);
        }

        generateEnumTypeVariables(vars, contract);

        return vars;
    }

    private void generateEnumTypeVariables(Map<String, Object> vars, DeclineReplaceMessage contract) {

        // convert reference to a map of list in case reference contains multiple values
        contract.getReferences().stream().filter(f -> f.getReferenceType() != null)
                .collect(Collectors.toMap(BCReference::getReferenceType, // key mapper
                        reference -> {
                            // value mapper
                            ArrayList<BCReference> val = new ArrayList<>();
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

    }

}
