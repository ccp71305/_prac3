package com.inttra.mercury.booking.util;

import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Contract;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

@Slf4j
public class BookingServiceUtil {
    
    public static void supplementNatureOfCargoAndServiceType(Contract contract) {
            contract.calcEquipment().stream()
                    .filter(equipment -> equipment.getEquipmentSizeCode() != null
                            && StringUtils.isNotBlank(equipment.getEquipmentSizeCode().getSizeCodeValue()))
                    .forEach(equipment -> {
                        String sizeCodeValue = equipment.getEquipmentSizeCode().getSizeCodeValue();
                        if ("BRBU".equalsIgnoreCase(sizeCodeValue)) {
                            contract.setCargoBreakBulkIndicator(true);
                            setEquipmentCustomValues(contract, equipment, "RRBU");
                        } else if ("RORO".equalsIgnoreCase(sizeCodeValue)) {
                            contract.setCargoRoRoIndicator(true);
                            setEquipmentCustomValues(contract, equipment, "RRBU");
                        }
                    });
    }

    public static void setEquipmentCustomValues(Contract contract, Equipment equipment, String serviceType) {
        if (Channel.WEB == contract.getChannel()) {
            equipment.setServiceType(serviceType);
            equipment.getEquipmentSizeCode().setSizeCodeType("MutuallyDefined");
        }
    }
}
