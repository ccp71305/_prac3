package com.inttra.mercury.vas.model.hapaglloyd.routing;

import com.inttra.mercury.vas.model.inttra.constants.RestrictionCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HapagLlyodRoutingRestrictionReason {

    private RestrictionCode restrictionCode;
    private String restrictionDescription;
    private Integer openTeuForStandardContainer;
    private Integer openPlugsForActiveReefer;
    private Integer openWeightInKgm;
}
