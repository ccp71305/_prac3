package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.google.inject.Inject;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import org.apache.commons.lang3.StringUtils;

public class EquipmentValidations {

    private static final MessageSupport messages = new MessageSupport("EquipmentValidations");
    private ReferenceDataService referenceDataService;
    static final String ERROR_215170 = "215170";
    static final String ERROR_215171 = "215171";

    @Inject
    public EquipmentValidations(ReferenceDataService referenceDataService) {
        this.referenceDataService = referenceDataService;
    }

    public List<ValidationError> equipmentNumberDuplicateCheck(ConfirmPendingMessage confirmPendingMessage, ValidationContext context) {

        List<ValidationError> errors = new ArrayList<>();
        HashMap<String, String> containerNumbers = new HashMap<>();

        confirmPendingMessage.calcEquipment().forEach(equipment -> {
            if (StringUtils.isNotBlank(equipment.getIdentifierValue())) {
                if (containerNumbers.containsKey(equipment.getIdentifierValue())) {
                    errors.add(ValidationError.builder(messages, ERROR_215170)
                            .identifierValue(equipment.getIdentifierValue())
                            .actualLength(confirmPendingMessage.calcEquipment().indexOf(equipment) + 1)
                            .equipmentSizeCodeType(equipment.getEquipmentSizeCode() != null ? equipment.getEquipmentSizeCode().getSizeCodeValue() : "")
                            .build());
                } else {
                    containerNumbers.put(equipment.getIdentifierValue(), "1");
                }
            }
        });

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
}
