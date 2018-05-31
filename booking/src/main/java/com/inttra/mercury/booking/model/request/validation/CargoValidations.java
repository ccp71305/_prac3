package com.inttra.mercury.booking.model.request.validation;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.validation.ValidationHelper;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CargoValidations {
    private static final String ERROR_215094 = "215094";
    private static final MessageSupport messages = new MessageSupport("CargoValidations");
    private ValidationHelper validationHelper;

    @Inject
    public CargoValidations(ValidationHelper validationHelper) {
        this.validationHelper = validationHelper;
    }

    public List<ValidationError> checkForGrossWeight(BookingRequestContract bookingRequestContract,
                                                    ValidationContext validationContext) {
        if (bookingRequestContract.getCargoLines() != null) {
            for (int index = 0; index < bookingRequestContract.getCargoLines().size(); index++) {
                CargoLine cargoLine = bookingRequestContract.getCargoLines().get(index);
                if (cargoLine != null&& cargoLine.getOuterPackage() != null &&
                    cargoLine.getOuterPackage().getPackageDetails() != null &&
                    cargoLine.getOuterPackage().getPackageDetails().getGoodsGrossWeight() != null) {
                    String grossWeightValue = cargoLine.getOuterPackage().getPackageDetails().getGoodsGrossWeight().getWeightValue();
                    if(!Strings.isNullOrEmpty(grossWeightValue)) {
                        if (!(validationHelper.checkForPositiveWholeNumber(grossWeightValue) ||
                            validationHelper.checkForThreeDecimalPoint(grossWeightValue))) {
                            return Arrays.asList(ValidationError.builder(messages, ERROR_215094)
                                .identifierValue(grossWeightValue).actualLength(index + 1)
                                .build());
                        }
                    }
                }
            }
        }
        return Collections.emptyList();
    }
}
