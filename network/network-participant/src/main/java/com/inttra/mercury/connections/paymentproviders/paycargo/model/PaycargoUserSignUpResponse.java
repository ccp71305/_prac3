package com.inttra.mercury.connections.paymentproviders.paycargo.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;

@AllArgsConstructor
@NoArgsConstructor
@lombok.Data
@Builder
public class PaycargoUserSignUpResponse {

    @NotNull
    private Result result;

    private Data data;

    private String token;
}
