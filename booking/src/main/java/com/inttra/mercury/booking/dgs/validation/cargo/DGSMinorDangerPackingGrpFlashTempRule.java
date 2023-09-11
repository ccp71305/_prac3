package com.inttra.mercury.booking.dgs.validation.cargo;

import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Types.TemperatureType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.DangerType;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.util.CollectionSupport;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

public class DGSMinorDangerPackingGrpFlashTempRule extends DGSCargoRule {
    
    private static final String RULE_NAME = "DGS_MINOR_DANGER_PK_GRP_FLASH_TEMP_RULE";
    private static final String RULE_DESC = "Flashpoint temperatures, in 23-60 degrees Celsius range, must be provided for dangerous goods with IMO Classification Code 3 and Packing Group III. This requirement does not apply to UN Numbers 1123, 1204, 1261, 2059, 3064, 3343, 3357, and 3379.";
    public static final String ERROR_997006 = "997006";
    private static final String PRIMARY_IMO_CLASS_VALUE_TO_CHECK = "3";

    public DGSMinorDangerPackingGrpFlashTempRule(){
        super(RULE_NAME, RULE_DESC);
    }
    @Override
    public ValidationError evaluateDGSRule(DangerousGoods dgs) {
        ValidationError error = null;
        List<String> undgListExclusionList = CollectionSupport.list("1123", "1204", "1261", "2059", "3064", "3343",
                "3357", "3379" );
        if(dgs != null) {
            if(PRIMARY_IMO_CLASS_VALUE_TO_CHECK.equals(dgs.getCode()) 
                    && dgs.getPackageDangerType() == DangerType.MinorDanger
                    && (StringUtils.isNotBlank(dgs.getUndgNumber()) && !undgListExclusionList.contains(dgs.getUndgNumber())))
            {
                if(dgs.getShipmentFlashPointType() == TemperatureType.CEL
                        && (StringUtils.isBlank(dgs.getShipmentFlashpoint()) || 
                        (Float.parseFloat(dgs.getShipmentFlashpoint()) < 23 || Float.parseFloat(dgs.getShipmentFlashpoint()) > 60) )){
                    error = ValidationError.builder(messages, ERROR_997006) .build();
                }
                if(dgs.getShipmentFlashPointType() == TemperatureType.FAH
                        && (StringUtils.isBlank(dgs.getShipmentFlashpoint()) ||
                        (toCelsius(dgs.getShipmentFlashpoint()) < 23 || toCelsius(dgs.getShipmentFlashpoint()) > 60) )){
                    error = ValidationError.builder(messages, ERROR_997006) .build();
                }

                if (StringUtils.isEmpty(dgs.getShipmentFlashpoint())) {
                    error = ValidationError.builder(messages, ERROR_997006).build();
                }
            }
        }
        return error;
    }
}
