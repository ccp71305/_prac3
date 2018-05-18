package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.validation.ValidationHelper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import org.apache.commons.lang3.StringUtils;

public class EquipmentValidations {

    private static final MessageSupport messages = new MessageSupport("EquipmentValidations");
    private ReferenceDataService referenceDataService;
    private ValidationHelper validationHelper;
    static final String ERROR_215170 = "215170";
    static final String ERROR_215171 = "215171";
    static final String ERROR_215180 = "215180";

    @Inject
    public EquipmentValidations(ReferenceDataService referenceDataService, ValidationHelper validationHelper) {
        this.referenceDataService = referenceDataService;
        this.validationHelper = validationHelper;
    }

    public List<ValidationError> equipmentNumberDuplicateCheck(ConfirmPendingMessage confirmPendingMessage, ValidationContext context) {

        List<ValidationError> errors = new ArrayList<>();
        HashMap<String, String> containerNumbers = new HashMap<>();
        List<Equipment> equipmentList = confirmPendingMessage.calcEquipment();

        for (int i = 0; i < equipmentList.size(); i++) {
            if (StringUtils.isNotBlank(equipmentList.get(i).getIdentifierValue())) {
                if (containerNumbers.containsKey(equipmentList.get(i).getIdentifierValue())) {
                    errors.add(ValidationError.builder(messages, ERROR_215170)
                            .identifierValue(equipmentList.get(i).getIdentifierValue())
                            .actualLength(i + 1)
                            .equipmentSizeCodeType(equipmentList.get(i).getEquipmentSizeCode() != null ? equipmentList.get(i).getEquipmentSizeCode().getSizeCodeValue() : "")
                            .build());
                } else {
                    containerNumbers.put(equipmentList.get(i).getIdentifierValue(), "1");
                }
            }
        }

        return errors;
    }

    public List<ValidationError> checkEquipmentCodes(ConfirmPendingMessage confirmPendingMessage, ValidationContext context) {
        List<ValidationError> validationErrorList = new ArrayList<>();
        confirmPendingMessage.calcEquipment().forEach(equipment -> {
            if(equipment.getEquipmentSizeCode() != null) {
                if(!referenceDataService.getContainerGroupType(equipment.getEquipmentSizeCode().getSizeCodeValue()).isPresent()) {
                    validationErrorList.add(ValidationError.builder(messages, ERROR_215171)
                    .identifierValue(equipment.getEquipmentSizeCode().getSizeCodeValue())
                        .actualLength(confirmPendingMessage.calcEquipment().indexOf(equipment) + 1).build());
                }
            }
        });
        return  validationErrorList;
    }

    public List<ValidationError> checkForContainerNetWeight(ConfirmPendingMessage confirmPendingMessage, ValidationContext context) {
        List<ValidationError> validationErrorList = new ArrayList<>();
        for (int index = 0; index < confirmPendingMessage.calcEquipment().size(); index++) {
            Equipment equipment = confirmPendingMessage.calcEquipment().get(index);
            if(equipment != null && equipment.getNetWeight() != null) {
                String weightValue = equipment.getNetWeight().getWeightValue();
                if(!Strings.isNullOrEmpty(weightValue)) {
                    if(!(validationHelper.checkForPositiveWholeNumber(weightValue) || validationHelper.checkForThreeDecimalPoint(weightValue))) {
                        validationErrorList.add(ValidationError.builder(messages, ERROR_215180)
                            .identifierValue(weightValue).actualLength(index + 1)
                            .equipmentSizeCodeType(Optional.ofNullable(equipment)
                                .map(Equipment::getEquipmentSizeCode).map(EquipmentSizeCode::getSizeCodeValue)
                                .orElse(""))
                            .build());
                    }
                }
            }
        }
        return  validationErrorList;
    }
}
