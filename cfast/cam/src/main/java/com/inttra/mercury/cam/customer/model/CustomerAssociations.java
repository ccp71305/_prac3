package com.inttra.mercury.cam.customer.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerAssociations {

    private boolean managing;
    private boolean referenced;
}
