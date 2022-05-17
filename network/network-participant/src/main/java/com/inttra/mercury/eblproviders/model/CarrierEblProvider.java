package com.inttra.mercury.eblproviders.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CarrierEblProvider {
    private String carrierScac;
    private List<String> eblProviders;
    private List<String> eblProviderCodes;
}
