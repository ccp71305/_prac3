package com.inttra.mercury.booking.dgs.validation.cargo;

import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Types.TemperatureType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.DangerType;
import com.inttra.mercury.booking.validation.ValidationError;
import org.apache.commons.lang3.StringUtils;

public class DGSMinorDangerPackingGrpFlashTempViscousRule extends DGSCargoRule{

    private static final String RULE_NAME = "DGS_MINOR_DANGER_PK_GRP_FLASH_TEMP_VISCOUS_RULE";
    private static final String RULE_DESC = "Viscous information must be provided for dangerous goods with Packing Group III, when Flashpoint temperature is less than 23 degree Celsius.";
    public static final String ERROR_997007 = "997007";

    public DGSMinorDangerPackingGrpFlashTempViscousRule(){
        super(RULE_NAME, RULE_DESC);
    }
    
    @Override
    public ValidationError evaluateDGSRule(DangerousGoods dgs) {
        ValidationError error = null;        
        if(dgs != null) {
            if(StringUtils.isNotBlank(dgs.getImoCode2())
                    && dgs.getPackageDangerType() == DangerType.MinorDanger
                    && dgs.getShipmentFlashPointType() == TemperatureType.CEL
                    && (StringUtils.isBlank(dgs.getShipmentFlashpoint()) || Float.parseFloat(dgs.getShipmentFlashpoint()) < 23)
                    )
            {
                if(StringUtils.isBlank(dgs.getAdditionalInformation())){
                    error = ValidationError.builder(messages, ERROR_997007) .build();
                }
            }
            if(StringUtils.isNotBlank(dgs.getImoCode2())
                    && dgs.getPackageDangerType() == DangerType.MinorDanger
                    && dgs.getShipmentFlashPointType() == TemperatureType.FAH
                    && (StringUtils.isBlank(dgs.getShipmentFlashpoint()) || toCelsius(dgs.getShipmentFlashpoint()) < 23)
            )
            {
                if(StringUtils.isBlank(dgs.getAdditionalInformation())){
                    error = ValidationError.builder(messages, ERROR_997007) .build();
                }
            }
        }
        return error;
    }
}
