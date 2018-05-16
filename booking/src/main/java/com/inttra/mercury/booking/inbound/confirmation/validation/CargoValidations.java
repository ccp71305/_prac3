package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class CargoValidations {
    private static final String ERROR_215094 = "215094";
    private static final MessageSupport messages = new MessageSupport("CargoValidations");

    public List<ValidationError> checkGrossWeight(ConfirmPendingMessage confirmPendingMessage, ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();
        Double weight;

        if (confirmPendingMessage.getCargoLines() != null) {
            for (int i = 0; i < confirmPendingMessage.getCargoLines().size(); i++) {
                if (confirmPendingMessage.getCargoLines().get(i).getOuterPackage() != null
                        && confirmPendingMessage.getCargoLines().get(i).getOuterPackage().getPackageDetails() != null
                        && confirmPendingMessage.getCargoLines().get(i).getOuterPackage().getPackageDetails().getGoodsGrossWeight() != null
                        && StringUtils.isNotBlank(confirmPendingMessage.getCargoLines().get(i).getOuterPackage().getPackageDetails().getGoodsGrossWeight().getWeightValue())) {
                    try {
                        weight = Double.parseDouble(confirmPendingMessage.getCargoLines().get(i).getOuterPackage().getPackageDetails().getGoodsGrossWeight().getWeightValue());
                        if (weight < 0
                                || confirmPendingMessage.getCargoLines().get(i).getOuterPackage().getPackageDetails().getGoodsGrossWeight().getWeightValue().contains(",")
                                || (weight.toString().contains(".") && (weight.toString().length() - weight.toString().indexOf(".") - 1) > 3)) {
                            errors.add(ValidationError.builder(messages, ERROR_215094).identifierValue(weight.toString()).actualLength(i + 1).build());
                        }
                    } catch (Exception ex) {
                        errors.add(ValidationError.builder(messages, ERROR_215094)
                                .identifierValue(confirmPendingMessage.getCargoLines().get(i).getOuterPackage().getPackageDetails().getGoodsGrossWeight().getWeightValue())
                                .actualLength(i + 1).build());
                    }
                }
            }
        }
        return errors;
    }
}
