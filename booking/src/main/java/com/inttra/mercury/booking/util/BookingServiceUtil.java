package com.inttra.mercury.booking.util;

import com.inttra.mercury.booking.model.Contract;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.function.Consumer;
import java.util.function.Supplier;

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
                            && oog.getLength() != null && oog.getLength().getValue()!=null && oog.getLength().getType() != null 
                            && oog.getWidth() != null && oog.getWidth().getValue()!=null && oog.getWidth().getType() != null 
                            && oog.getHeight() != null && oog.getHeight().getValue()!=null && oog.getHeight().getType() !=null) 
                    .forEach(oog -> oog.setNumberOfTransportableUnits(1));
        }

    }

    public static void trimPackageDescription(Contract contract) {
        contract.calcPackageDetails().forEach(packageDetail -> {
            trimDescription(packageDetail::getTypeDescription, packageDetail::setTypeDescription);
            trimDescription(packageDetail::getInTypeDescription, packageDetail::setInTypeDescription);
            trimDescription(packageDetail::getInInTypeDescription, packageDetail::setInInTypeDescription);
        });
    }

        private static void trimDescription(Supplier<String> getter, Consumer<String> setter) {
            String description = getter.get();
            if (description != null && description.length() > 100) {
                setter.accept(description.substring(0, 100));
            }
        }
}
