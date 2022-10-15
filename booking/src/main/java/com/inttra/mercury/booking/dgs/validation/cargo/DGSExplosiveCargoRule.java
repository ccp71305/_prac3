package com.inttra.mercury.booking.dgs.validation.cargo;

import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.validation.ValidationError;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

public class DGSExplosiveCargoRule extends DGSCargoRule {

    private static final String RULE_NAME = "DGS_CARGO_EXPLOSIVE_RULE";
    private static final String RULE_DESC = "Net Explosive Content weight must be provided for explosives (IMO Classification Code starting with 1).";
    public static final String ERROR_997001 = "997001";

    public DGSExplosiveCargoRule(){
        super(RULE_NAME, RULE_DESC);
    }

    @Override
    public ValidationError evaluateDGSRule(DangerousGoods dgs) {
        ValidationError error = null;
        if(dgs != null) {
            if(StringUtils.isNotBlank(dgs.getCode())){
                if(dgs.getCode().startsWith("1") 
                        && (Objects.isNull(dgs.getNetNetWeight()) || StringUtils.isBlank(dgs.getNetNetWeight().getWeightValue()))
                ){
                    error = ValidationError.builder(messages, ERROR_997001) .build();
                }
            }
        }
        return error;
    }
}
