package com.inttra.mercury.subscriptions.config;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class SubscriptionConfig {
    @NotNull
    private String saltKey;

    @NotNull
    private String passwordKey;
}
