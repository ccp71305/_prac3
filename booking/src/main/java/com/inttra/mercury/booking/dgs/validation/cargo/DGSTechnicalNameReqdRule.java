package com.inttra.mercury.booking.dgs.validation.cargo;

import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.validation.ValidationError;
import org.apache.commons.lang3.StringUtils;

public class DGSTechnicalNameReqdRule extends DGSCargoRule{

    private static final String RULE_NAME = "DGS_TECHNICAL_NAME_REQD_RULE";
    private static final String RULE_DESC = "Technical Name must be provided for UN Number {UN Number}";
    public static final String ERROR_997008 = "997008";

    public DGSTechnicalNameReqdRule(){
        super(RULE_NAME, RULE_DESC);
    }
    
    @Override
    public ValidationError evaluateDGSRule(DangerousGoods dgs) {
        ValidationError error = null;
        if(dgs != null) {
            if(StringUtils.isNotBlank(dgs.getUndgNumber()) && dgs.isTechnicalNameRequired()){
                if(StringUtils.isBlank(dgs.getTechnicalName())){
                    error = ValidationError.builder(messages, ERROR_997008)
                            .identifierValue(dgs.getUndgNumber())
                            .build();
                }
            }
        }
        return error;
    }
}
