package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSizeCodeType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EquipmentSizeCode {
    private EquipmentSizeCodeType sizeCodeType;

    private BigDecimal sizeCodeValue;

    private String sizeCodeDescription;
}
