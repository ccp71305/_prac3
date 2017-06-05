package com.inttra.mercury.subscriptions.model;

import lombok.Data;

import java.util.List;

@Data
public class Subscription {
    private int subscriptionId;
    private int participantId;
    private String contextCode;
    private List<Action> actions;
}
