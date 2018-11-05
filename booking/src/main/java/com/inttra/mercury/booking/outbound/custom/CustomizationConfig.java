package com.inttra.mercury.booking.outbound.custom;

import lombok.Data;

import java.util.Map;

@Data
public class CustomizationConfig {
    
    private Map<Integer, Map<String, String>> regionConfig;
    private Map<Integer, Map<String, String>> globalIdConfig;
}
