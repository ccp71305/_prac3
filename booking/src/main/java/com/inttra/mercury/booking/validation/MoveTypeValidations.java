package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.util.MessageSupport;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Applies for MoveType validations
 */
@NoArgsConstructor
public class MoveTypeValidations {

    static final String ERROR_666666 = "666666";
    static final String MOVE_TYPE = "moveType";
    private static final MessageSupport messages = new MessageSupport("MoveTypeValidations");


    public List<ValidationError> checkMoveTypeExists(BookingRequestContract contract, ValidationContext context) {
        List<ValidationError> errorList = new ArrayList<>();

        if(contract.getMoveType() == null) {
            errorList.add(ValidationError.builder(messages, ERROR_666666)
                    .invalidFieldName(MOVE_TYPE).build());
        }

        return errorList;
    }
}
