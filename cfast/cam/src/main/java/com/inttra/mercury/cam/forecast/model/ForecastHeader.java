package com.inttra.mercury.cam.forecast.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public final class ForecastHeader {
    @NotBlank
    private String customerKey;

    @NotNull
    private Integer portOfLoadId;

    @NotNull
    private Integer portOfDischargeId;

    @NotBlank
    private String containerType;

    @NotNull
    @Valid
    private List<AllocationPreferenceHeader> allocationPreferenceHeaders;
}
