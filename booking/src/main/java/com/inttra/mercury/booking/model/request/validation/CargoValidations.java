package com.inttra.mercury.booking.model.request.validation;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.GoodsReference;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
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
    private static final String ERROR_215147 = "215147";
    private static final String ERROR_215331 = "215331";

    private static final String REEFER_TEMP_REGEX1 = "^(-{0,1})(\\d{3})$";
    private static final String REEFER_TEMP_REGEX2 = "^^(\\+{0,1})(\\d{3})$";
    private static final String REEFER_TEMP_REGEX3 = "^(-{0,1})(\\d{2})(\\.{1})(\\d{0,1})$";
    private static final String REEFER_TEMP_REGEX4 = "^(\\+{0,1})(\\d{2})(\\.{1})(\\d{0,1})$";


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
        for (int index = 0; index < bookingRequestContract.calcPackageDetails().size(); index++) {
            PackageDetails packageDetail = bookingRequestContract.calcPackageDetails().get(index);

            // weight validation
            if (packageDetail.getGoodsGrossWeight() != null) {
                String grossWeightValue = packageDetail.getGoodsGrossWeight().getWeightValue();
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
            if (packageDetail.getGoodsGrossVolume() != null) {
                String grossVolumeValue = String.valueOf(packageDetail.getGoodsGrossVolume().getVolumeValue());
                if (!Strings.isNullOrEmpty(grossVolumeValue)) {
                    if (!(validationHelper.checkForPositiveWholeNumber(grossVolumeValue) ||
                            validationHelper.checkForFourDecimalPoint(grossVolumeValue))) {
                        errors.add(ValidationError.builder(messages, ERROR_215097)
                                .identifierValue(grossVolumeValue).actualLength(index + 1)
                                .build());
                    }
                }
            }

            //check references
            if (packageDetail.getGoodsReferences() != null) {
                checkReferenceLength(packageDetail.getGoodsReferences(), errors);
            }

            //DGS Validations
            if(packageDetail.getDangerousGoods() != null && packageDetail.getDangerousGoods().size() >0 ){
                dgsValidations(packageDetail.getDangerousGoods(), errors);

            }
        }
        return errors;
    }

    private void checkReferenceLength(List<GoodsReference> references, List<ValidationError> errors) {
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

    private void dgsValidations(List<DangerousGoods> dangerousGoods, List<ValidationError> errors){
        dangerousGoods.forEach(dangerousGood -> {
            if(StringUtils.isNotBlank(dangerousGood.getCode())){
                checkShipperName(dangerousGood, errors);
                flashPointTemperatureFormatCheck(dangerousGood, errors);
            }
        });
    }

    //215147 - A proper shipping name is required for dangerous goods.
    private void checkShipperName(DangerousGoods dangerousGoods, List<ValidationError> errors) {
        if(StringUtils.isBlank(dangerousGoods.getShippingName())) {
            errors.add(ValidationError.builder(messages, ERROR_215147) .build());
        }
    }

    //215331: The format of the dangerous goods flash point temperature is invalid.
    private void flashPointTemperatureFormatCheck(DangerousGoods dangerousGoods, List<ValidationError> errors) {
        if (!Strings.isNullOrEmpty(dangerousGoods.getShipmentFlashpoint())) {
            if (!(dangerousGoods.getShipmentFlashpoint().matches(REEFER_TEMP_REGEX1)
                    || dangerousGoods.getShipmentFlashpoint().matches(REEFER_TEMP_REGEX2)
                    || dangerousGoods.getShipmentFlashpoint().matches(REEFER_TEMP_REGEX3)
                    || dangerousGoods.getShipmentFlashpoint().matches(REEFER_TEMP_REGEX4))) {
                errors.add(ValidationError.builder(messages, ERROR_215331).build());
            }
        }
    }
}
