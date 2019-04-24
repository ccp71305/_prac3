package com.inttra.mercury.cam.customer.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Intended to represent customer as smallest unit in other entities
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerUnit {
    private String customerKey;
    private String name;
    private String alias;

    public static CustomerUnit of(Customer customer) {
        return CustomerUnit.builder()
                .customerKey(customer.getCustomerKey())
                .name(customer.getName())
                .alias(customer.getAlias())
                .build();
    }
}
