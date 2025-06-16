package com.inttra.mercury.booking.service;

import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.validation.BookingReinstatementValidations;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class BookingReinstatementServiceTest {

    private BookingReinstatementValidations validations;
    private BookingReinstatementService service;

    @BeforeEach
    void setUp() {
        validations = mock(BookingReinstatementValidations.class);
        service = new BookingReinstatementService(validations);
    }

    @Test
    void testValidateReinstatement_BookingNull_NoAction() {
        MetaData metaData = mock(MetaData.class);
        Contract contract = mock(Contract.class);
        ValidationContext context = mock(ValidationContext.class);
        EnrichedAttributes attributes = mock(EnrichedAttributes.class);

        when(context.getBooking()).thenReturn(null);

        // Should not throw or interact
        service.validateReinstatement(metaData, contract, context, attributes);
        verifyNoInteractions(validations);
    }

    @Test
    void testValidateReinstatement_BookingStateNotDeclineOrCancel_NoAction() {
        MetaData metaData = mock(MetaData.class);
        Contract contract = mock(Contract.class);
        ValidationContext context = mock(ValidationContext.class);
        EnrichedAttributes attributes = mock(EnrichedAttributes.class);

        Booking booking = mock(Booking.class);
        when(context.getBooking()).thenReturn(booking);
        when(booking.calcState()).thenReturn(BookingState.REQUEST);

        service.validateReinstatement(metaData, contract, context, attributes);
        verifyNoInteractions(validations);
    }

    @Test
    void testValidateReinstatement_BookingDetailsNull_NoException() {
        MetaData metaData = mock(MetaData.class);
        Contract contract = mock(Contract.class);
        ValidationContext context = mock(ValidationContext.class);
        EnrichedAttributes attributes = mock(EnrichedAttributes.class);

        Booking booking = mock(Booking.class);
        when(context.getBooking()).thenReturn(booking);
        when(booking.calcState()).thenReturn(BookingState.DECLINE);
        when(booking.getDetails()).thenReturn(null);

        service.validateReinstatement(metaData, contract, context, attributes);
        verifyNoInteractions(validations);
    }

    @Test
    void testValidateReinstatement_BookingDetailsEmpty_NoException() {
        MetaData metaData = mock(MetaData.class);
        Contract contract = mock(Contract.class);
        ValidationContext context = mock(ValidationContext.class);
        EnrichedAttributes attributes = mock(EnrichedAttributes.class);

        Booking booking = mock(Booking.class);
        when(context.getBooking()).thenReturn(booking);
        when(booking.calcState()).thenReturn(BookingState.CANCEL);
        when(booking.getDetails()).thenReturn(Collections.emptyList());

        service.validateReinstatement(metaData, contract, context, attributes);
        verifyNoInteractions(validations);
    }

    @Test
    void testValidateReinstatement_NoMatchingBookingDetail_NoException() {
        MetaData metaData = mock(MetaData.class);
        Contract contract = mock(Contract.class);
        ValidationContext context = mock(ValidationContext.class);
        EnrichedAttributes attributes = mock(EnrichedAttributes.class);

        Booking booking = mock(Booking.class);
        when(context.getBooking()).thenReturn(booking);
        when(booking.calcState()).thenReturn(BookingState.CANCEL);

        BookingDetail detail = mock(BookingDetail.class);
        when(detail.getState()).thenReturn(BookingState.DECLINE);
        when(detail.getShipmentId()).thenReturn(""); // Not valid
        when(booking.getDetails()).thenReturn(List.of(detail));

        service.validateReinstatement(metaData, contract, context, attributes);
        verifyNoInteractions(validations);
    }

    @Test
    void testValidateReinstatement_ValidationErrors_ThrowsException() {
        MetaData metaData = mock(MetaData.class);
        Contract contract = mock(Contract.class);
        ValidationContext context = mock(ValidationContext.class);
        EnrichedAttributes attributes = mock(EnrichedAttributes.class);

        Booking booking = mock(Booking.class);
        when(context.getBooking()).thenReturn(booking);
        when(booking.calcState()).thenReturn(BookingState.DECLINE);

        BookingDetail detail = mock(BookingDetail.class);
        when(detail.getState()).thenReturn(BookingState.REQUEST);
        when(detail.getShipmentId()).thenReturn("SHIP123");
        when(detail.getBookerId()).thenReturn("BOOKER1");
        when(booking.getDetails()).thenReturn(List.of(detail));

        ValidationError error = mock(ValidationError.class);
        when(validations.shipmentIdMustBeUnique("SHIP123", "BOOKER1", false)).thenReturn(List.of(error));

        // contract.getBookingStateValue() is used in exception message
        when(contract.getBookingStateValue()).thenReturn(BookingState.REQUEST);

        doNothing().when(error).calcMessage(any(), any());

        BookingValidationException ex = assertThrows(BookingValidationException.class, () ->
                service.validateReinstatement(metaData, contract, context, attributes)
        );
        assertTrue(ex.getMessage().contains("Validation errors in reinstatement"));
        assertEquals(List.of(error), ex.getErrors());
        assertEquals(contract, ex.getContract());
    }
}