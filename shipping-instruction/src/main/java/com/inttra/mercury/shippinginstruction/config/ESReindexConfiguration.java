package com.inttra.mercury.shippinginstruction.config;

import lombok.Data;

@Data
public class ESReindexConfiguration {
    private String sourceIndex;
    private String targetIndex;
    private String alias;
}
