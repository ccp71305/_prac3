package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CargoValidations {
    static final String ERROR_215094 = "215094";

    private static final MessageSupport messages = new MessageSupport("CargoValidations");

    public List<ValidationError> checkGrossWeight(ConfirmPendingMessage confirmPendingMessage, ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();

        if (confirmPendingMessage.getCargoLines() != null) {
            confirmPendingMessage.getCargoLines().forEach(cargoLine -> {
                if (cargoLine.getOuterPackage() != null
                        && cargoLine.getOuterPackage().getPackageDetails() != null
                        && cargoLine.getOuterPackage().getPackageDetails().getGoodsGrossWeight() != null
                        && StringUtils.isNotBlank(cargoLine.getOuterPackage().getPackageDetails().getGoodsGrossWeight().getWeightValue())) {
                    try{
                        Double.parseDouble(cargoLine.getOuterPackage().getPackageDetails().getGoodsGrossWeight().getWeightValue());
                    }
                    catch (Exception ex){
                        /*errors.add(ValidationError.builder(messages, ERROR_215094). (equipment.getIdentifierValue())
                                .actualLength(confirmPendingMessage.calcEquipment().indexOf(equipment) + 1)
                                .equipmentSizeCodeType(equipment.getEquipmentSizeCode() != null ? equipment.getEquipmentSizeCode().getSizeCodeValue() : "")
                                .build());*/
                    }
                }
            });
        }
        return Collections.emptyList();
    }
}
