package com.inttra.mercury.subscriptions.model;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class CustomizationConfiguration {

    private Integer id;
    private String subscriptionIdentifier;
    private String module;
    private String context;
    private String displayName;
    private String name;
    private boolean areCarrierScacsRequired;
}
