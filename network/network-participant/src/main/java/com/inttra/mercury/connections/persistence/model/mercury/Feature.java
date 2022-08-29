package com.inttra.mercury.connections.persistence.model.mercury;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.base.Strings;
import lombok.Getter;

import java.util.Arrays;
import java.util.stream.Collectors;

public enum Feature {
    CONNECTION_RULE_UPDATES("ConnectionRulesUpdates", "Updates performed on Carrier Connection rules."),
    CONNECTION_CARRIER_UPDATES("ConnectionCarrierUpdates", "Approvals/Denials/Pending Info updates on the connection requests by carrier"),
    CONNECTION_CUSTOMER_REQUESTS("ConnectionCustomerRequests", "Customer requests/updates for new carrier connections"),
    LOA_UPDATES("LOAUpdates", "Updates on LOA requirements for a given Customer"),
    ENABLE_CONNECTION_RULE("EnableConnectionRule", "Updates to enable / disable connection rule for a given carrier");


    @Getter
    private String code;

    @Getter
    private String description;

    private Feature(String code, String description) {
        this.code = code;
        this.description = description;
    }

    private static final String expectedValues;

    static {
        expectedValues = Arrays.stream(Feature.values())
                .map(Feature::getCode)
                .collect(Collectors.joining(", "));
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static Feature fromCode(@JsonProperty("feature") String code) {
         if(Strings.isNullOrEmpty(code)) {
             throw new IllegalArgumentException("feature value cannot be empty");
         }

        return Arrays.stream(Feature.values()).filter(value -> code.equalsIgnoreCase(value.getCode()))
                .findFirst().orElseThrow(() -> new IllegalArgumentException(String.format("Invalid value: %s. Expected Values: %s", code, expectedValues)));
    }
}
