package com.inttra.mercury.cam.forecast.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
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

    @NotEmpty
    @Valid
    private List<AllocationPreferenceHeader> allocationPreferenceHeaders;
}
