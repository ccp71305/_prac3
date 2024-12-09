package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.carrierrule.model.ValidationType;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MoveType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class MoveTypeValidationsTest {
    private final String ERROR_KEY = "666666";
    private BookingRequestContract bookingRequestContract;
    private MoveTypeValidations moveTypeValidations;

    @BeforeEach
    public void setUp() {
        bookingRequestContract = new BookingRequestContract();
        moveTypeValidations = new MoveTypeValidations();
    }

    @Test
    public void testMissingMoveType() {
        bookingRequestContract.setMoveType(null);
        List<ValidationError> errors = moveTypeValidations.checkMoveTypeExists(bookingRequestContract, null);
        assertThat(errors).isNotEmpty();
        assertThat(errors.stream().
                filter(o -> o != null && o.getValidationType() != null)
                .allMatch(o -> o.getValidationType().equalsIgnoreCase(ValidationType.ERROR.getValidationType())));
        assertThat(errors.get(0).getKey()).isEqualTo(ERROR_KEY);

        bookingRequestContract.setMoveType(MoveType.DoorToDoor);
        errors = moveTypeValidations.checkMoveTypeExists(bookingRequestContract, null);
        assertThat(errors.size()==0);
    }
}
