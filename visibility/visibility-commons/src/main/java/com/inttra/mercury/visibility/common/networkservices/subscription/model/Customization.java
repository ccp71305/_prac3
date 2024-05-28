package com.inttra.mercury.visibility.common.networkservices.subscription.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Customization {

    boolean enabled;

    String name;

    List<String> carrierSCACs;
}
