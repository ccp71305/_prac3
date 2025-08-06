package com.inttra.mercury.booking.outbound.email.subject;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ErrorEmailSubjectGeneratorTest {

    private ErrorEmailSubjectGenerator subjectGenerator;

    @BeforeEach
    void setUp() {
        subjectGenerator = new ErrorEmailSubjectGenerator();
    }

    @Test
    void generateCustomerValidateEmailSubject_returnsDefaultWhenContractIsNull() {
        String result = subjectGenerator.generateCustomerValidateEmailSubject(null);
        assertEquals(ErrorEmailSubjectGenerator.INTTRA_BOOKING_2_0_ERROR, result);
    }

    @Test
    void generateCustomerValidateEmailSubject_includesShipmentId() {
        Contract contract = mock(Contract.class);
        when(contract.getShipmentId()).thenReturn("SHIP123");

        String result = subjectGenerator.generateCustomerValidateEmailSubject(contract);

        assertEquals(ErrorEmailSubjectGenerator.INTTRA_BOOKING_2_0_ERROR + " SHIP123", result);
    }

    @Test
    void generateCarrierValidateEmailSubject_includesCarrierReferenceAndInttraReference() {
        Contract contract = mock(Contract.class);
        when(contract.getCarrierReferenceNumber()).thenReturn("CARRIER123");
        when(contract.getInttraReference()).thenReturn("INTTRA456");

        String result = subjectGenerator.generateCarrierValidateEmailSubject(contract);

        assertTrue(result.contains("Carrier Booking Number: CARRIER123"));
        assertTrue(result.contains("INTTRA Reference Number: INTTRA456"));
    }

    @Test
    void generateCarrierValidateEmailSubject_includesPortOfLoad() {
        Contract contract = mock(BookingRequestContract.class);
        Leg leg = mock(Leg.class);
        Location location = mock(Location.class);
        BookingState bookingState = mock(BookingState.class); // Mock BookingState

        when(location.getIdentifierValue()).thenReturn("PORT123");
        when(leg.getStage()).thenReturn(TransportStageType.MainCarriage);
        when(leg.getStartLocation()).thenReturn(location);
        when(((BookingRequestContract) contract).getTransportLegs()).thenReturn(List.of(leg));
        when(contract.getBookingStateValue()).thenReturn(bookingState); // Return mocked BookingState
        when(bookingState.isCarrierStatus()).thenReturn(false); // Mock isCarrierStatus behavior

        String result = subjectGenerator.generateCarrierValidateEmailSubject(contract);

        assertTrue(result.contains("POL: PORT123"));
    }

    @Test
    void generateInternalSubject_appendsInternalEmail() {
        Contract contract = mock(Contract.class);
        when(contract.getCarrier()).thenReturn(null);

        String result = subjectGenerator.generateInternalSubject(contract);

        assertTrue(result.endsWith("; Internal Email"));
    }

    @Test
    void getMainCarriagePortOfLoad_returnsNullOnException() {
        Contract contract = mock(Contract.class);
        when(contract.getBookingStateValue()).thenThrow(new RuntimeException("Test Exception"));

        String result = subjectGenerator.generateCarrierValidateEmailSubject(contract);

        assertNotNull(result);
    }
}