package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.common.validation.TemperatureFormatValidationAndConversion;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

import static com.inttra.mercury.booking.model.request.validation.CargoValidations.checkDgsContacts;

@Slf4j
public class CargoValidations {

    private final ReferenceDataService referenceDataService;
    private static final String ERROR_215094 = "215094";
    private static final String ERROR_215079 = "215079";
    private static final String ERROR_999990 = "999990";
    private static final String ERROR_221111 = "221111";
    private static final String ERROR_215147 = "215147";
    private static final String ERROR_215331 = "215331";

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
            if(packageDetails.get(i).getDangerousGoods() != null && !packageDetails.get(i).getDangerousGoods().isEmpty() ) {
                dgsValidations(packageDetails.get(i).getDangerousGoods(), errors);
            }
        }


        return errors;
    }

    public void checkForCargoPackageCount(PackageDetails packageDetails, int loopIndex, List<ValidationError> errors ) {
        if(packageDetails.getCount() != null && packageDetails.getCount() > 0) {
            if(Strings.isNullOrEmpty(packageDetails.getTypeValue()) && Strings.isNullOrEmpty(packageDetails.getTypeDescription())) {
                errors.add(ValidationError.builder(cargoMessages, ERROR_221111).actualLength(loopIndex + 1).build());
            }
        }
    }

    public void checkGrossWeight(PackageDetails packageDetails, int loopIndex, List<ValidationError> errors) {
        double doubleWeightValue;
        Weight weight = packageDetails.getGoodsGrossWeight();
        if (weight != null  && StringUtils.isNotBlank(weight.getWeightValue())) {
            String stringWeightValue = weight.getWeightValue();
            boolean isError = false;
            try {
                doubleWeightValue = Double.parseDouble(stringWeightValue);
                if (doubleWeightValue < 0 || Weight.isInvalidWeight(stringWeightValue)) {
                    isError = true;
                }
            } catch (Exception ex) {
                log.error("Error parsing weight value", ex);
                isError = true;
            }
            if (isError) {
                errors.add(ValidationError.builder(cargoMessages, ERROR_215094)
                        .identifierValue(stringWeightValue)
                        .actualLength(loopIndex + 1)
                        .packageType(packageDetails.getPackageType() != null ? packageDetails.getPackageType().toString() : "OUTER")
                        .build());
            }
        }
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

    public void checkReferenceLength(PackageDetails packageDetails, List<ValidationError> errors) {
        if (packageDetails.getGoodsReferences() != null) {
            packageDetails.getGoodsReferences().forEach(reference -> {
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

    private void dgsValidations(List<DangerousGoods> dangerousGoods, List<ValidationError> errors){
        dangerousGoods.forEach(dangerousGood -> {
            if(StringUtils.isNotBlank(dangerousGood.getCode())){
                checkShipperName(dangerousGood, errors);
                flashPointTemperatureFormatCheck(dangerousGood, errors);
            }
            if (dangerousGood.getContacts() != null) {
                checkDgsContacts(dangerousGood.getContacts(), errors);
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
            String convertedTemp = TemperatureFormatValidationAndConversion.validateAndConvertValues(dangerousGoods.getShipmentFlashpoint());
            if (convertedTemp == null) {
                errors.add(ValidationError.builder(cargoMessages, ERROR_215331).build());
            } else {
                dangerousGoods.setShipmentFlashpoint(convertedTemp);
            }
        }
    }

}
