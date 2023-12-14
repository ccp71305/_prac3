package com.inttra.mercury.connections.paymentproviders.paycargo.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class Result {

    @NotEmpty
    private String msg;

    @NotNull
    @Positive
    private Integer code;
}