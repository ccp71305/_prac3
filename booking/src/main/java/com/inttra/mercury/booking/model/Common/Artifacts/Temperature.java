package com.inttra.mercury.booking.model.Common.Artifacts;

import com.inttra.mercury.booking.model.Common.Types.TemperatureType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Temperature {
  private TemperatureType type;
  private BigDecimal value;
}
