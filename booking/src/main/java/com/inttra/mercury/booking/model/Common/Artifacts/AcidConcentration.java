package com.inttra.mercury.booking.model.Common.Artifacts;

import com.inttra.mercury.booking.model.INTTRACommon.Types.AcidConcentrationType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AcidConcentration {
    private AcidConcentrationType type;

    private BigDecimal value;
}
