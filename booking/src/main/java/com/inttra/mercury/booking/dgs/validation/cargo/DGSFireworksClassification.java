package com.inttra.mercury.booking.dgs.validation.cargo;

import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.util.CollectionSupport;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

public class DGSFireworksClassification extends DGSCargoRule {

    private static final String RULE_NAME = "DGS_FIREWORKS_CLASSIFICATION";
    private static final String RULE_DESC = "Fireworks Classification reference must be provided in General Comments for dangerous goods with UN Numbers 0333, 0334, 0335, 0336, and 0337.";
    public static final String ERROR_997002 = "997002";

    public DGSFireworksClassification(){
        super(RULE_NAME, RULE_DESC);
    }

    @Override
    public ValidationError evaluateDGSRule(DangerousGoods dgs) {
        ValidationError error = null;
        List<String> undgList = CollectionSupport.list("0333", "0334", "0335", "0336", "0337");                
        if(dgs != null) {
            if(StringUtils.isNotBlank(dgs.getUndgNumber())){
                if(undgList.contains(dgs.getUndgNumber()) && StringUtils.isBlank(dgs.getAdditionalInformation())){
                    error = ValidationError.builder(messages, ERROR_997002) .build();
                }
            }
        }
        return error;
    }
}
