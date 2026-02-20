package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class SplitHazardousGoodsDetails {

    private String equipmentIdentifier;
    private Integer packageCount;
    private Weight netnetWeight;
    private Volume netVolume;
}
