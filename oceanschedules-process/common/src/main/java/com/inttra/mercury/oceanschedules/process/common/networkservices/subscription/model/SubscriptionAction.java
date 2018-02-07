package com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
@Builder
public class SubscriptionAction {
    private Integer subscriptionId;
    private Integer actionId;
    private String targetType;
    private Integer targetId;
}
