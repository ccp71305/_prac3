package com.inttra.mercury.booking.model.request.validation;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.GoodsReference;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.validation.ValidationHelper;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class CargoValidations {
    private static final String ERROR_215094 = "215094";
    private static final String ERROR_215097 = "215097";
    private static final String ERROR_215077 = "215077";
    private static final String ERROR_999990 = "999990";

    private static final MessageSupport referenceMessages = new MessageSupport("ReferenceValidations");
    private static final MessageSupport messages = new MessageSupport("CargoValidations");
    private ValidationHelper validationHelper;

    @Inject
    public CargoValidations(ValidationHelper validationHelper) {
        this.validationHelper = validationHelper;
    }

    public List<ValidationError> executeCargoValidations(BookingRequestContract bookingRequestContract,
                                                           ValidationContext validationContext) {
        List<ValidationError> errors = new ArrayList<>();
        if (bookingRequestContract.getCargoLines() != null) {
            for (int index = 0; index < bookingRequestContract.getCargoLines().size(); index++) {
                CargoLine cargoLine = bookingRequestContract.getCargoLines().get(index);
                if (cargoLine != null&& cargoLine.getOuterPackage() != null &&
                    cargoLine.getOuterPackage().getPackageDetails() != null) {

                    // weight validation
                    if (cargoLine.getOuterPackage().getPackageDetails().getGoodsGrossWeight() != null) {
                        String grossWeightValue = cargoLine.getOuterPackage().getPackageDetails().getGoodsGrossWeight().getWeightValue();
                        if (!Strings.isNullOrEmpty(grossWeightValue)) {
                            if (!(validationHelper.checkForPositiveWholeNumber(grossWeightValue) ||
                                    validationHelper.checkForThreeDecimalPoint(grossWeightValue))) {
                                errors.add(ValidationError.builder(messages, ERROR_215094)
                                        .identifierValue(grossWeightValue).actualLength(index + 1)
                                        .build());
                            }
                        }
                    }

                    // volume validation
                    if (cargoLine.getOuterPackage().getPackageDetails().getGoodsGrossVolume() != null) {
                        String grossVolumeValue = String.valueOf(cargoLine.getOuterPackage().getPackageDetails().getGoodsGrossVolume().getVolumeValue());
                        if (!Strings.isNullOrEmpty(grossVolumeValue)) {
                            if (!(validationHelper.checkForPositiveWholeNumber(grossVolumeValue) ||
                                    validationHelper.checkForFourDecimalPoint(grossVolumeValue))) {
                                errors.add(ValidationError.builder(messages, ERROR_215097)
                                        .identifierValue(grossVolumeValue).actualLength(index + 1)
                                        .build());
                            }
                        }
                    }

                    //check rereferences
                    if (cargoLine.getOuterPackage().getPackageDetails().getGoodsReferences() != null){
                        checkReferenceLength(cargoLine.getOuterPackage().getPackageDetails().getGoodsReferences(), errors);
                    }
                }
            }
        }
        return errors;
    }

    public void checkReferenceLength(List<GoodsReference> references, List<ValidationError> errors) {
            references.forEach(reference -> {
                        switch (reference.getType().toString()) {
                            case "UniqueConsignmentNumber":
                            case "CanadianCargoControlNumber":
                                if (StringUtils.isNotBlank(reference.getValue()) && reference.getValue().length() > 45) {
                                    errors.add(ValidationError.builder(referenceMessages, ERROR_999990)
                                            .name(reference.getType().getDescription())
                                            .actualLength(45)
                                            .identifierValue(reference.getValue().substring(0, 25))
                                            .build());
                                }
                                break;
                            default:
                                if (StringUtils.isNotBlank(reference.getValue()) && reference.getValue().length() > 35) {
                                    errors.add(ValidationError.builder(referenceMessages, ERROR_999990)
                                            .name(reference.getType().getDescription())
                                            .actualLength(35)
                                            .identifierValue(reference.getValue().substring(0, 25))
                                            .build());
                                }
                                break;

                        }
                    }
            );
    }
}
