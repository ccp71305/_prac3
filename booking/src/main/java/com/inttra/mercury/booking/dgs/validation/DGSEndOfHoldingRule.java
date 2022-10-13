package com.inttra.mercury.booking.dgs.validation;

import com.inttra.mercury.booking.dgs.validation.DGSCargoRule;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.util.CollectionSupport;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Objects;

public class DGSEndOfHoldingRule extends DGSCargoRule {

    private static final String RULE_NAME = "DGS_End_Of_Holding_Rule";
    private static final String RULE_DESC = "End of Holding Time must be provided for dangerous goods with UN Numbers 1003, 1038, 1073, 1913, 1951, 1961, 1963, 1966, 1970, 1972, 2186, 2201, 2591, 3136, 3138, 3311, and 3312.";
    public static final String ERROR_997004 = "997004";

    public DGSEndOfHoldingRule(){
        super(RULE_NAME, RULE_DESC);
    }
    @Override
    public ValidationError evaluateDGSRule(DangerousGoods dgs) {
        ValidationError error = null;
        List<String> undgList = CollectionSupport.list("1003", "1038", "1073", "1913", "1951", "1961", "1963", "1966", "1966", "1970", "1972", "2186", "2201", "2591", "3136", "3138", "3311", "3312");
        if(dgs != null) {
            if(StringUtils.isNotBlank(dgs.getUndgNumber())){
                if(undgList.contains(dgs.getUndgNumber()) && Objects.isNull(dgs.getEndOfHoldingTime())){
                    error = ValidationError.builder(messages, ERROR_997004) .build();
                }
            }
        }
        return error;
    }
}
