package com.inttra.mercury.visibility.wm.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CargoVisibilitySubscriptionResponse {

    private String type;

    private String clientReference;

    private String subscriptionReference;

    private String carrierName;

    private String carrierScac;

    private List<String> responseReason = new ArrayList<>();

    private List<CargoVisibilityReference> references = new ArrayList<>();
}
