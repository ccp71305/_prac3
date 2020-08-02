package com.inttra.mercury.auth.config.assertion;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CustomizationParameter {

    private String name;
    private String value;
}
