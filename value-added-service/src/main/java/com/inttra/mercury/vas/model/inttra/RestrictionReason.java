package com.inttra.mercury.vas.model.inttra;

import com.inttra.mercury.vas.model.inttra.constants.RestrictionCode;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * This represents reasons why container space is not available and possible info on container availability
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "This represents reasons why container space is not available and possible info on container " +
        "availability")
public class RestrictionReason {

    private RestrictionCode restrictionCode;
    private String restrictionDescription;
    private Integer openTeuForStandardContainer;
    private Integer openPlugsForActiveReefer;
    private Integer openWeightInKgm;
}
