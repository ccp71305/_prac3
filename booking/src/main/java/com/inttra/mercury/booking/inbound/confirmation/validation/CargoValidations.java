package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

public class CargoValidations {
    static final String ERROR_215094 = "215094";

    private static final MessageSupport messages = new MessageSupport("LocationValidations");

    public List<ValidationError> checkGrossWeight(ConfirmPendingMessage confirmPendingMessage, ValidationContext context) {

        if (confirmPendingMessage.getCargoLines() != null) {
            confirmPendingMessage.getCargoLines().forEach(cargoLine -> {
                if (cargoLine.getOuterPackage() != null
                        && cargoLine.getOuterPackage().getPackageDetails() != null
                        && cargoLine.getOuterPackage().getPackageDetails().getGoodsGrossWeight() != null) {



                }
            });
        }
        return Collections.emptyList();
    }
}
