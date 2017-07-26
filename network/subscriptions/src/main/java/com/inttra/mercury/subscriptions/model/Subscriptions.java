package com.inttra.mercury.subscriptions.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class Subscriptions {
    private List<Subscription> subscriptions;
}
