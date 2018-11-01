package com.inttra.mercury.booking.outbound.email.converter;

import com.google.inject.Inject;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.outbound.services.EmailReferences;
import com.inttra.mercury.email.module.EmailSenderConfig;

import java.time.Clock;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;

public class DeclineReplaceEmailVariablesConverter {
    private EmailSenderConfig emailSenderConfig;
    private Clock clock;

    @Inject
    public DeclineReplaceEmailVariablesConverter(EmailSenderConfig emailSenderConfig, Clock clock) {
        this.emailSenderConfig = emailSenderConfig;
        this.clock = clock;
    }

    public Map<String, Object> convert(DeclineReplaceMessage contract,
                                       Channel channel,
                                       EmailReferences referenceNumberFromRequestAmend,
                                       Integer version) {
        Map<String, Object> vars = new HashMap<>();

        vars.put("sourceEmail", emailSenderConfig.getSourceEmail());
        vars.put("ProcessedTimeInGMT", VariablesConverterSupport.generateProcessedTime(clock));
        vars.put("Contract", contract);
        vars.put("Channel", channel);
        vars.put("ReferenceNumberFromRequestAmend", referenceNumberFromRequestAmend);
        vars.put("transactionContact", contract.getTransactionContact());
        vars.put("Version", version);
        vars.put("SubjectTitle", contract.getBookingStateValue().getEmailSubject());

        if (referenceNumberFromRequestAmend != null) {
            vars.put("ShowMultipleReference", StringUtils.isNotEmpty(referenceNumberFromRequestAmend.getFreightForwarderRefNumber())
            || StringUtils.isNotEmpty(referenceNumberFromRequestAmend.getShipperReferenceNumber()));
        }

        for (TransactionParty party : contract.getParties()) {
            vars.put(party.getPartyRole(), party);
        }

        return vars;
    }

}
