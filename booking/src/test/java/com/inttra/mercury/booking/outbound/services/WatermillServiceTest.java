package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.model.MultiVersionAttributes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("WatermillService - createWatermillPayload Tests")
class WatermillServiceTest {

    private WatermillService watermillService;

    @Mock
    private Contract mockContract;

    @Mock
    private BookingDetail mockBookingDetail;

    @Mock
    private EnrichedAttributes mockEnrichedAttributes;

    @Mock
    private MultiVersionAttributes mockMultiVersionAttributes;

    private BookingState testBookingState;

    @BeforeEach
    void setUp() {
        watermillService = new WatermillService(null, null, null);
        testBookingState = BookingState.CONFIRM;
    }

    @Test
    @DisplayName("Should create watermill payload with all carrier information from detail")
    void shouldCreateWatermillPayloadWithCarrierInfo() {
        // Given
        String carrierId = "CARRIER123";
        String carrierName = "Test Carrier";
        String carrierScac = "TSCAC";


        when(mockBookingDetail.getCarrierId()).thenReturn(carrierId);
        when(mockBookingDetail.getCarrierName()).thenReturn(carrierName);
        when(mockBookingDetail.getCarrierScac()).thenReturn(carrierScac);
        when(mockBookingDetail.getState()).thenReturn(testBookingState);
        when(mockBookingDetail.getEnrichedAttributes()).thenReturn(mockEnrichedAttributes);
        when(mockEnrichedAttributes.getMultiVersionAttributes()).thenReturn(mockMultiVersionAttributes);
        when(mockMultiVersionAttributes.getPartyMap()).thenReturn(new HashMap<>());

        // When
        BookingDetail result = watermillService.createWatermillPayload(mockContract, mockBookingDetail);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getPayload()).isEqualTo(mockContract);
        assertThat(result.getState()).isEqualTo(testBookingState);
        assertThat(result.getCarrierId()).isEqualTo(carrierId);
        assertThat(result.getCarrierName()).isEqualTo(carrierName);
        assertThat(result.getCarrierScac()).isEqualTo(carrierScac);
        assertThat(result.getEnrichedAttributes()).isNotNull();
        assertThat(result.getEnrichedAttributes().getMultiVersionAttributes()).isNotNull();
    }
}

