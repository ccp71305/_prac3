package com.inttra.mercury.subscriptions.model;


import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class SubscriptionQuery {
    private final List<Integer> participantIds;
    private final String contextEventType;

}

