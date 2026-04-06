package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import jakarta.validation.Valid;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CargoLine {

    private Integer lineNumber;

    @Valid
    private OuterPackage outerPackage;
}
