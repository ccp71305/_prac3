package com.inttra.mercury.oceanschedules.process.commons.networkservices.subscription.model;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Data
@Getter
@Setter
public class SubscriptionsResponse {
    private List<Subscription> subscriptions;
}
