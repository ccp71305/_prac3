package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class CargoValidations {

    private ReferenceDataService referenceDataService;
    private static final String ERROR_215094 = "215094";
    private static final String ERROR_215079 = "215079";
    private static final String ERROR_999990 = "999990";
    private static final String ERROR_221110 = "221110";
    private static final String ERROR_221111 = "221111";
    private static final String ERROR_215147 = "215147";
    private static final String ERROR_215331 = "215331";

    private static final String REEFER_TEMP_REGEX1 = "^(-{0,1})(\\d{3})$";
    private static final String REEFER_TEMP_REGEX2 = "^^(\\+{0,1})(\\d{3})$";
    private static final String REEFER_TEMP_REGEX3 = "^(-{0,1})(\\d{2})(\\.{1})(\\d{0,1})$";
    private static final String REEFER_TEMP_REGEX4 = "^(\\+{0,1})(\\d{2})(\\.{1})(\\d{0,1})$";

    private static final MessageSupport cargoMessages = new MessageSupport("CargoValidations");
    private static final MessageSupport referenceMessages = new MessageSupport("ReferenceValidations");


    @Inject
    public CargoValidations(ReferenceDataService referenceDataService) {
        this.referenceDataService = referenceDataService;
    }

    public List<ValidationError> executeCargoValidations(ConfirmPendingMessage confirmPendingMessage, ValidationContext context) {
        List<PackageDetails> packageDetails = confirmPendingMessage.calcPackageDetails();
        List<ValidationError> errors = new ArrayList<>();

        for (int i = 0; i < packageDetails.size(); i++) {
            checkPackageType(packageDetails.get(i), i, errors);
            checkGrossWeight(packageDetails.get(i), i, errors);
            checkReferenceLength(packageDetails.get(i), errors);
            checkForCargoPackageCount(packageDetails.get(i), i, errors);
            if(packageDetails.get(i).getDangerousGoods() != null && packageDetails.get(i).getDangerousGoods().size() >0 ) {
                dgsValidations(packageDetails.get(i).getDangerousGoods(), errors);
            }
        }


        return errors;
    }

    public void checkForCargoPackageCount(PackageDetails packageDetails, int loopIndex, List<ValidationError> errors ) {
        //Commented out the validation as part of Cargo count relaxation for carrier YML
        /*if (!Strings.isNullOrEmpty(packageDetails.getTypeValue()) || !Strings.isNullOrEmpty(packageDetails.getTypeDescription())) {
            if(packageDetails.getCount() == null || packageDetails.getCount() == 0) {
                errors.add(ValidationError.builder(cargoMessages, ERROR_221110).actualLength(loopIndex + 1).build());
            }
        }*/
        if(packageDetails.getCount() != null && packageDetails.getCount() > 0) {
            if(Strings.isNullOrEmpty(packageDetails.getTypeValue()) && Strings.isNullOrEmpty(packageDetails.getTypeDescription())) {
                errors.add(ValidationError.builder(cargoMessages, ERROR_221111).actualLength(loopIndex + 1).build());
            }
        }
    }

    public List<ValidationError> checkGrossWeight(PackageDetails packageDetails, int loopIndex, List<ValidationError> errors) {
        double doubleWeightValue;
        Weight weight = packageDetails.getGoodsGrossWeight();
        if (weight != null  && StringUtils.isNotBlank(weight.getWeightValue())) {
            String stringWeightValue = weight.getWeightValue();
            Boolean isError = false;
            try {
                doubleWeightValue = Double.parseDouble(stringWeightValue);
                if (doubleWeightValue < 0 || weight.isInvalidWeight(stringWeightValue)) {
                    isError = true;
                }
            } catch (Exception ex) {
                isError = true;
            }
            if (isError) {
                errors.add(ValidationError.builder(cargoMessages, ERROR_215094)
                        .identifierValue(stringWeightValue)
                        .actualLength(loopIndex + 1).build());
            }
        }
        return errors;
    }

    public void checkPackageType(PackageDetails packageDetails, int loopIndex, List<ValidationError> errors) {
        if (packageDetails.calcPackageTypeCodeType() != null
                && StringUtils.isNotBlank(packageDetails.calcPackageTypeCodeType().name())
                && StringUtils.isNotBlank(packageDetails.getTypeValue())) {
            if (!referenceDataService.getPackageType(packageDetails.calcPackageTypeCodeType(), packageDetails.getTypeValue()).isPresent()) {
                errors.add(ValidationError.builder(cargoMessages, ERROR_215079)
                        .identifierValue(packageDetails.getTypeValue())
                        .actualLength(loopIndex + 1).build());
            }
        }
    }

    public List<ValidationError> checkReferenceLength(PackageDetails packageDetails, List<ValidationError> errors) {
        if (packageDetails.getGoodsReferences() != null) {
            packageDetails.getGoodsReferences().stream().forEach(reference -> {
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
        return errors;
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
            errors.add(ValidationError.builder(cargoMessages, ERROR_215147) .build());
        }
    }

    //215331: The format of the dangerous goods flash point temperature is invalid.
    private void flashPointTemperatureFormatCheck(DangerousGoods dangerousGoods, List<ValidationError> errors) {
        if (!Strings.isNullOrEmpty(dangerousGoods.getShipmentFlashpoint())) {
            if (!(dangerousGoods.getShipmentFlashpoint().matches(REEFER_TEMP_REGEX1)
                    || dangerousGoods.getShipmentFlashpoint().matches(REEFER_TEMP_REGEX2)
                    || dangerousGoods.getShipmentFlashpoint().matches(REEFER_TEMP_REGEX3)
                    || dangerousGoods.getShipmentFlashpoint().matches(REEFER_TEMP_REGEX4))) {
                errors.add(ValidationError.builder(cargoMessages, ERROR_215331).build());
            }
        }
    }

}
