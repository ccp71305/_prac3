package com.inttra.mercury.carrierservice.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.geography.model.Continent;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CarrierServiceAutocomplete {

    private final Integer serviceId;
    private final Integer carrierId;
    private final String serviceName;
    private final List<Continent> squashedTradeLane;

}
