package com.inttra.mercury.booking.outbound.email.converter;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.booking.outbound.diffGenerator.model.TranslatedDiff;
import com.inttra.mercury.email.module.EmailSenderConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.Clock;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RequestAmendEmailVariablesConverterTest {

    @Mock
    private EmailSenderConfig mockEmailSenderConfig;

    @Mock
    private Clock mockClock;

    private RequestAmendEmailVariablesConverter converter;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(mockClock.instant()).thenReturn(java.time.Instant.now()); // Ensure Clock has a valid Instant
        when(mockClock.getZone()).thenReturn(java.time.ZoneId.systemDefault()); // Ensure Clock has a valid ZoneId
        converter = new RequestAmendEmailVariablesConverter(mockEmailSenderConfig, mockClock);
    }

    @Test
    void testConstructor() {
        assertNotNull(converter);
    }

    @Test
    void testConvert_ValidInputs() {
        BookingRequestContract mockContract = mock(BookingRequestContract.class);
        Channel mockChannel = mock(Channel.class);
        BookingState mockBookingState = mock(BookingState.class);
        List<TranslatedDiff> mockDiff = new ArrayList<>();

        when(mockEmailSenderConfig.getSourceEmail()).thenReturn("test@example.com");
        when(mockContract.getTransactionContact()).thenReturn(Contact.builder().name("test").emails(Collections.singletonList("test@example.com")).build());
        when(mockContract.isPerContainerReleaseFlag()).thenReturn(true);
        when(mockContract.getBookingStateValue()).thenReturn(mockBookingState); // Mock BookingState
        when(mockBookingState.getEmailSubject()).thenReturn("Test Subject"); // Mock EmailSubject

        Map<String, Object> result = converter.convert(mockContract, mockChannel, 1, mockDiff);

        assertNotNull(result);
        assertEquals("test@example.com", result.get("sourceEmail"));
        assertTrue((Boolean) result.get("ShowCustomerPreference"));
        assertEquals("Test Subject", result.get("SubjectTitle"));
    }

   
    @Test
    void  testConvert_EmptyDiff() {
        BookingRequestContract mockContract = mock(BookingRequestContract.class);
        Channel mockChannel = mock(Channel.class);
        BookingState mockBookingState = mock(BookingState.class);

        when(mockContract.getBookingStateValue()).thenReturn(mockBookingState); // Mock BookingState
        when(mockBookingState.getEmailSubject()).thenReturn("Test Subject"); // Mock EmailSubject

        Map<String, Object> result = converter.convert(mockContract, mockChannel, 1, new ArrayList<>());

        assertNotNull(result);
        assertTrue(result.containsKey("SubjectTitle"));
        assertEquals("Test Subject", result.get("SubjectTitle"));
    }

    @Test
    void testConvert_WithTransportLegs() {
        BookingRequestContract mockContract = mock(BookingRequestContract.class);
        Channel mockChannel = mock(Channel.class);
        Leg mockLeg = mock(Leg.class);
        BookingState mockBookingState = mock(BookingState.class);

        when(mockLeg.getStage()).thenReturn(TransportStageType.MainCarriage);
        when(mockContract.getTransportLegs()).thenReturn(List.of(mockLeg));
        when(mockContract.getBookingStateValue()).thenReturn(mockBookingState); // Mock BookingState
        when(mockBookingState.getEmailSubject()).thenReturn("Test Subject"); // Mock EmailSubject

        Map<String, Object> result = converter.convert(mockContract, mockChannel, 1, new ArrayList<>());

        assertNotNull(result);
        assertEquals(mockLeg, result.get("FirstMainCarriage"));
        assertEquals(mockLeg, result.get("LastMainCarriage"));
        assertEquals("Test Subject", result.get("SubjectTitle"));
    }

    @Test
    void testConvert_WithReferences() {
        BookingRequestContract mockContract = mock(BookingRequestContract.class);
        BookingState mockBookingState = mock(BookingState.class);
        BRReference mockReference = mock(BRReference.class);

        when(mockContract.getBookingStateValue()).thenReturn(mockBookingState); // Mock BookingState
        when(mockBookingState.getEmailSubject()).thenReturn("Test Subject"); // Mock EmailSubject
        when(mockReference.getReferenceType()).thenReturn(BRReferenceType.BillOfLadingNumber);
        when(mockReference.getReferenceValue()).thenReturn("123");
        when(mockContract.getReferences()).thenReturn(List.of(mockReference));

        Map<String, Object> result = converter.convert(mockContract, null, null, null);

        assertNotNull(result);
        assertTrue(result.containsKey("BillOfLadingNumber"));
        assertEquals("Test Subject", result.get("SubjectTitle"));
    }
}