package com.inttra.mercury.booking.dgs.validation;

import com.inttra.mercury.booking.dgs.validation.DGSEquipmentRule;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.validation.ValidationError;
import org.apache.commons.lang3.StringUtils;

import java.util.List;


public class DGSEquipmentFumigationRule extends DGSEquipmentRule {

    private static final String RULE_NAME = "DGS_EQUIPMENT_FUMIGATION_RULE";
    private static final String RULE_DESC = "Fumigation details must be provided for UN Number 3359.";
    public static final String ERROR_997003 = "997003";

    public DGSEquipmentFumigationRule(){
        super(RULE_NAME, RULE_DESC);
    }
    

    @Override
    public ValidationError evaluateDGSEquipmentRule(DangerousGoods dangerousGood, List<Equipment> equipmentList) {
        ValidationError error = null;
        if(dangerousGood != null) {
            if(StringUtils.isNotBlank(dangerousGood.getUndgNumber())){
                if("3359".equals(dangerousGood.getUndgNumber()) && !isFumigationDetailPresent(equipmentList)){
                    error = ValidationError.builder(messages, ERROR_997003) .build();
                }
            }
        }
        return error;
    }
    
    private boolean isFumigationDetailPresent(List<Equipment> equipmentList){
        boolean retValue = false;
        for(Equipment equipment : equipmentList){
            if(equipment.getFumigationDateAndTime() != null && !StringUtils.isBlank(equipment.getFumigationTypeAndAmount())){
                retValue = true;
                break;
            }
        }
        return retValue;
    }
}
