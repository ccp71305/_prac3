package com.inttra.mercury.booking.model.Common.Artifacts;

import com.inttra.mercury.booking.model.INTTRACommon.Types.HumidityPercentageType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HumidityPercentage {
    private HumidityPercentageType type;

    private BigDecimal value;
}
