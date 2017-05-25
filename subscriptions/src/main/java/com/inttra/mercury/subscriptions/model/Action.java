package com.inttra.mercury.subscriptions.model;

import lombok.Data;

@Data
public class Action {
    private int actionId;
    private int subscriptionId;
    private String targetType;
    private int targetId;
}
