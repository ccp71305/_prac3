package com.inttra.mercury.oceanschedules.process.commons.networkservices.subscription.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Data
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Subscription {
    private Integer subscriptionId;
    private Integer participantId;
    private String contextCode;
    private List<SubscriptionAction> actions;
}
