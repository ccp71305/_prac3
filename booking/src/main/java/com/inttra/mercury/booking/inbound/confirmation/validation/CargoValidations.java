package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.google.inject.Inject;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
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

    private static final MessageSupport cargoMessages = new MessageSupport("CargoValidations");
    private static final MessageSupport referenceMessages = new MessageSupport("ReferenceValidations");


    @Inject
    public CargoValidations(ReferenceDataService referenceDataService) {
        this.referenceDataService = referenceDataService;
    }

    public List<ValidationError> executeCargoValidations(ConfirmPendingMessage confirmPendingMessage, ValidationContext context) {
        List<CargoLine> cargoLineList = confirmPendingMessage.getCargoLines();
        List<ValidationError> errors = new ArrayList<>();

        if (cargoLineList != null) {
            for (int i = 0; i < cargoLineList.size(); i++) {
                if (cargoLineList.get(i).getOuterPackage() != null
                        && cargoLineList.get(i).getOuterPackage().getPackageDetails() != null) {
                    errors.addAll(checkPackageType(cargoLineList.get(i).getOuterPackage().getPackageDetails(), i));
                    errors.addAll(checkGrossWeight(cargoLineList.get(i).getOuterPackage().getPackageDetails(), i));
                    errors.addAll(checkReferenceLength(cargoLineList.get(i).getOuterPackage().getPackageDetails()));
                }
            }
        }
        return errors;
    }

    public List<ValidationError> checkGrossWeight(PackageDetails packageDetails, int loopIndex) {
        List<ValidationError> errors = new ArrayList<>();
        double weight;
        if (packageDetails.getGoodsGrossWeight() != null
                && StringUtils.isNotBlank(packageDetails.getGoodsGrossWeight().getWeightValue())) {
            try {
                weight = Double.parseDouble(packageDetails.getGoodsGrossWeight().getWeightValue());
                if (weight < 0
                        || packageDetails.getGoodsGrossWeight().getWeightValue().contains(",")
                        || (packageDetails.getGoodsGrossWeight().getWeightValue().contains(".")
                        && (packageDetails.getGoodsGrossWeight().getWeightValue().length() - packageDetails.getGoodsGrossWeight().getWeightValue().indexOf(".") - 1) > 3)) {
                    errors.add(ValidationError.builder(cargoMessages, ERROR_215094).identifierValue(packageDetails.getGoodsGrossWeight().getWeightValue()).actualLength(loopIndex + 1).build());
                }
            } catch (Exception ex) {
                errors.add(ValidationError.builder(cargoMessages, ERROR_215094)
                        .identifierValue(packageDetails.getGoodsGrossWeight().getWeightValue())
                        .actualLength(loopIndex + 1).build());
            }
        }
        return errors;
    }

    public List<ValidationError> checkPackageType(PackageDetails packageDetails, int loopIndex) {
        List<ValidationError> errors = new ArrayList<>();
        if (packageDetails.calcPackageTypeCodeType() != null
                && StringUtils.isNotBlank(packageDetails.calcPackageTypeCodeType().name())
                && StringUtils.isNotBlank(packageDetails.getTypeValue())) {
            if (!referenceDataService.getPackageType(packageDetails.calcPackageTypeCodeType(), packageDetails.getTypeValue()).isPresent()) {
                errors.add(ValidationError.builder(cargoMessages, ERROR_215079)
                        .identifierValue(packageDetails.getTypeValue())
                        .actualLength(loopIndex + 1).build());
            }
        }
        return  errors;
    }

    public List<ValidationError> checkReferenceLength(PackageDetails packageDetails) {
        List<ValidationError> errors = new ArrayList<>();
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

}