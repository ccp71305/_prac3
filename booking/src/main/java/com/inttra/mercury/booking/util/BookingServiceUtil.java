package com.inttra.mercury.booking.util;

import com.inttra.mercury.booking.model.Contract;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

@Slf4j
public class BookingServiceUtil {

    public static void supplementNatureOfCargo(Contract contract) {
        if(!contract.isCargoRoRoIndicator()){
            contract.calcEquipment().stream()
                    .map(equipment -> equipment.getEquipmentSizeCode())
                    .filter(sizeCode -> sizeCode != null && StringUtils.isNotBlank(sizeCode.getSizeCodeValue()))
                    .map(sizeCode -> sizeCode.getSizeCodeValue())
                    .filter(sizeCodeValue -> "RORO".equalsIgnoreCase(sizeCodeValue))
                    .findFirst()
                    .ifPresent(sizeCodeValue -> contract.setCargoRoRoIndicator(true));
        }

        if(!contract.isCargoBreakBulkIndicator()){
            contract.calcEquipment().stream()
                    .map(equipment -> equipment.getEquipmentSizeCode())
                    .filter(sizeCode -> sizeCode != null && StringUtils.isNotBlank(sizeCode.getSizeCodeValue()))
                    .map(sizeCode -> sizeCode.getSizeCodeValue())
                    .filter(sizeCodeValue -> "BRBU".equalsIgnoreCase(sizeCodeValue))
                    .findFirst()
                    .ifPresent(sizeCodeValue -> contract.setCargoBreakBulkIndicator(true));
        }

        if(contract.isCargoRoRoIndicator() || contract.isCargoBreakBulkIndicator()) {
            contract.calcPackageDetails().stream()
                    .map(pack -> pack.getOutOfGaugeDetails())
                    .filter(oog-> oog != null
                            && oog.getNumberOfTransportableUnits()<=0
                            && oog.getLength() != null && String.valueOf(oog.getLength().getValue())!=null && oog.getLength().getType() != null 
                            && oog.getWidth() != null && String.valueOf(oog.getWidth().getValue())!=null && oog.getWidth().getType() != null
                            && oog.getHeight() != null && String.valueOf(oog.getHeight().getValue())!=null && oog.getHeight().getType() !=null)
                    .forEach(oog -> oog.setNumberOfTransportableUnits(1));
        }

    }

}
