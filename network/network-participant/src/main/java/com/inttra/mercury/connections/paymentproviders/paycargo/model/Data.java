package com.inttra.mercury.connections.paymentproviders.paycargo.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@lombok.Data
public class Data {
    private String userId;
    private String payerId;
}
