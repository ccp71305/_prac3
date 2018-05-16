package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;

import java.util.Collections;
import java.util.List;

public class CargoValidations {
    static final String ERROR_215094 = "215094";
    static final String ERROR_215095 = "215095";

    private static final MessageSupport messages = new MessageSupport("LocationValidations");

    public List<ValidationError> checkGrossWeight(ConfirmPendingMessage confirmPendingMessage, ValidationContext context) {
        confirmPendingMessage.getCargoLines().forEach(cargoLine -> {
            //cargoLine.getOuterPackage().getPackageDetails().getGoodsGrossWeight().getWeightValue()
        });
      return   Collections.emptyList();
    }
}
