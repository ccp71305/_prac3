package com.inttra.mercury.booking.model.Common.Artifacts;

import com.inttra.mercury.booking.model.Common.Types.VolumeType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Volume {
    private VolumeType volumeType;
    private BigDecimal volumeValue;
}
