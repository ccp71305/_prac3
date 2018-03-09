package com.inttra.mercury.booking.networkservices.subscription.model;

import java.util.stream.Collectors;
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


    public List<SubscriptionAction> getEDIActions(){
        return actions.stream()
            .filter(action -> action.getTargetType().equalsIgnoreCase("IntegrationProfileFormat"))
            .collect(Collectors.toList());
    }
}
