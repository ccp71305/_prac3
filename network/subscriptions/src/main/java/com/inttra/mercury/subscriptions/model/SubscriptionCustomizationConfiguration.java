package com.inttra.mercury.subscriptions.model;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class SubscriptionCustomizationConfiguration {

    private Integer id;
    private String subscriptionType;
    private String module;
    private String context;
    private String displayName;
    private String name;
    private boolean isCarrierSCACsRequired;
}
