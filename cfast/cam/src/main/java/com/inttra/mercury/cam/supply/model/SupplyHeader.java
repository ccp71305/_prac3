package com.inttra.mercury.cam.supply.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.cam.core.model.RateType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public final class SupplyHeader {
    @NotBlank
    private String contractId;

    @NotBlank
    private String tradeLane;

    @NotNull
    private Integer serviceId;

    @NotNull
    private SupplyBy supplyBy;

    @NotNull
    private RateType rateType;

    @NotNull
    private Integer carrierParticipantId;

    private Integer portId;
}