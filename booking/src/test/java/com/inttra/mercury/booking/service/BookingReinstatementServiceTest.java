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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyBoolean;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class BookingReinstatementServiceTest {

    @Mock
    BookingReinstatementValidations validations;
    @Mock
    MetaData metaData;
    @Mock
    Contract contract;
    @Mock
    ValidationContext context;
    @Mock
    EnrichedAttributes attributes;
    @Mock
    Booking booking;
    @Mock
    BookingDetail detail;
    @Mock
    ValidationError error;

    @InjectMocks
    BookingReinstatementService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new BookingReinstatementService(validations);
    }

    @Test
    void testValidateReinstatement_BookingNull() {
        when(context.getBooking()).thenReturn(null);
        // Should not throw
        service.validateReinstatement(metaData, contract, context, attributes);
        verifyNoInteractions(validations);
    }

    @Test
    void testValidateReinstatement_FromStateNotDeclineOrCancel() {
        when(context.getBooking()).thenReturn(booking);
        when(booking.calcState()).thenReturn(BookingState.REQUEST);
        service.validateReinstatement(metaData, contract, context, attributes);
        verifyNoInteractions(validations);
    }

    @Test
    void testValidateReinstatement_NoBookingDetails() {
        when(context.getBooking()).thenReturn(booking);
        when(booking.calcState()).thenReturn(BookingState.CANCEL);
        when(booking.getDetails()).thenReturn(null);
        service.validateReinstatement(metaData, contract, context, attributes);
        verify(contract).setReinstated(true);
    }

    @Test
    void testValidateReinstatement_EmptyBookingDetails() {
        when(context.getBooking()).thenReturn(booking);
        when(booking.calcState()).thenReturn(BookingState.DECLINE);
        when(booking.getDetails()).thenReturn(Collections.emptyList());
        service.validateReinstatement(metaData, contract, context, attributes);
        verify(contract).setReinstated(true);
    }

    @Test
    void testValidateReinstatement_LatestCustomerVersionWithShipmentIdNull() {
        when(context.getBooking()).thenReturn(booking);
        when(booking.calcState()).thenReturn(BookingState.CANCEL);
        when(booking.getDetails()).thenReturn(List.of(detail));
        when(detail.getState()).thenReturn(BookingState.DECLINE);
        when(detail.getShipmentId()).thenReturn("");
        service.validateReinstatement(metaData, contract, context, attributes);
        verify(contract).setReinstated(true);
    }

    @Test
    void testValidateReinstatement_NoValidationErrors() {
        when(context.getBooking()).thenReturn(booking);
        when(booking.calcState()).thenReturn(BookingState.CANCEL);
        when(booking.getDetails()).thenReturn(List.of(detail));
        when(detail.getState()).thenReturn(BookingState.REQUEST);
        when(detail.getShipmentId()).thenReturn("SHIP1");
        when(detail.getBookerId()).thenReturn("BOOKER1");
        when(detail.getInttraReferenceNumber()).thenReturn("INTTRA1");
        when(detail.getOriginalInttraReferenceNumber()).thenReturn("ORIG1");
        when(validations.shipmentIdMustBeUnique(any(), any(), any(), any(), anyBoolean()))
                .thenReturn(Collections.emptyList());
        service.validateReinstatement(metaData, contract, context, attributes);
        verify(contract).setReinstated(true);
    }

    @Test
    void testValidateReinstatement_ValidationErrors_ThrowsException() {
        when(context.getBooking()).thenReturn(booking);
        when(booking.calcState()).thenReturn(BookingState.DECLINE);
        when(booking.getDetails()).thenReturn(List.of(detail));
        when(detail.getState()).thenReturn(BookingState.REQUEST);
        when(detail.getShipmentId()).thenReturn("SHIP1");
        when(detail.getBookerId()).thenReturn("BOOKER1");
        when(detail.getInttraReferenceNumber()).thenReturn("INTTRA1");
        when(detail.getOriginalInttraReferenceNumber()).thenReturn("ORIG1");
        when(validations.shipmentIdMustBeUnique(any(), any(), any(), any(), anyBoolean()))
                .thenReturn(List.of(error));
        doNothing().when(error).calcMessage(any(), any());

        assertThatThrownBy(() -> service.validateReinstatement(metaData, contract, context, attributes))
                .isInstanceOf(BookingValidationException.class)
                .hasMessageContaining("Validation errors in reinstatement");
        verify(error).calcMessage(any(), any());
    }
}