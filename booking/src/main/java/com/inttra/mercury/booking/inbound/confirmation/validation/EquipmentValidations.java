package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class EquipmentValidations {

    private static final String ERROR_215170 = "215170";
    private static final MessageSupport messages = new MessageSupport("EquipmentValidations");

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
}
