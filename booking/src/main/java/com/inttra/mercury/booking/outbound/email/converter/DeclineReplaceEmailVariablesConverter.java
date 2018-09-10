package com.inttra.mercury.booking.outbound.email.converter;

import com.google.inject.Inject;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.outbound.services.EmailReferences;
import com.inttra.mercury.email.module.EmailSenderConfig;
import org.apache.commons.lang3.StringUtils;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

public class DeclineReplaceEmailVariablesConverter {
    private EmailSenderConfig emailSenderConfig;

    @Inject
    public DeclineReplaceEmailVariablesConverter(EmailSenderConfig emailSenderConfig) {
        this.emailSenderConfig = emailSenderConfig;
    }

    public Map<String, Object> convert(DeclineReplaceMessage contract,
                                       Channel channel,
                                       EmailReferences referenceNumberFromRequestAmend,
                                       Integer version) {
        Map<String, Object> vars = new HashMap<>();

        vars.put("sourceEmail", emailSenderConfig.getSourceEmail());
        vars.put("ProcessedTimeInGMT", generateProcessedTime());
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

    public String generateProcessedTime() {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("EEEE, MMM dd, yyyy 'at' HH:mm z");
        simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
        return simpleDateFormat.format(System.currentTimeMillis());
    }
}
