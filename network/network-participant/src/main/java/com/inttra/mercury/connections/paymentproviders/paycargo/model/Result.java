package com.inttra.mercury.connections.paymentproviders.paycargo.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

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