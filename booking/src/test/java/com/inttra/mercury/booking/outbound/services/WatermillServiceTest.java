package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.model.MultiVersionAttributes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Optional;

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

    @Mock
    private NetworkParticipantService participantService;

    private BookingState testBookingState;

    @BeforeEach
    void setUp() {
        watermillService = new WatermillService(null, null, null, participantService);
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

    @Test
    @DisplayName("Should fallback to NetworkParticipant when carrierName and carrierScac are null in detail")
    void shouldFallbackToNetworkParticipantWhenCarrierInfoIsNull() {
        String carrierId = "CARRIER123";
        String participantName = "Participant Carrier Name";
        String participantScac = "PSCAC";

        NetworkParticipant networkParticipant = NetworkParticipant.builder()
                .name(participantName)
                .scacCode(participantScac)
                .build();

        when(mockBookingDetail.getCarrierId()).thenReturn(carrierId);
        when(mockBookingDetail.getCarrierName()).thenReturn(null);
        when(mockBookingDetail.getCarrierScac()).thenReturn(null);
        when(mockBookingDetail.getState()).thenReturn(testBookingState);
        when(mockBookingDetail.getEnrichedAttributes()).thenReturn(mockEnrichedAttributes);
        when(mockEnrichedAttributes.getMultiVersionAttributes()).thenReturn(mockMultiVersionAttributes);
        when(mockMultiVersionAttributes.getPartyMap()).thenReturn(new HashMap<>());
        when(participantService.getByInttraCompanyId(carrierId)).thenReturn(Optional.of(networkParticipant));

        BookingDetail result = watermillService.createWatermillPayload(mockContract, mockBookingDetail);

        assertThat(result).isNotNull();
        assertThat(result.getCarrierId()).isEqualTo(carrierId);
        assertThat(result.getCarrierName()).isEqualTo(participantName);
        assertThat(result.getCarrierScac()).isEqualTo(participantScac);
    }

    @Test
    @DisplayName("Should use detail carrierName and fallback to NetworkParticipant for carrierScac when only carrierScac is null")
    void shouldMixDetailAndParticipantWhenOnlyCarrierScacIsNull() {
        String carrierId = "CARRIER123";
        String detailCarrierName = "Detail Carrier Name";
        String participantScac = "PSCAC";

        NetworkParticipant networkParticipant = NetworkParticipant.builder()
                .name("Participant Name")
                .scacCode(participantScac)
                .build();

        when(mockBookingDetail.getCarrierId()).thenReturn(carrierId);
        when(mockBookingDetail.getCarrierName()).thenReturn(detailCarrierName);
        when(mockBookingDetail.getCarrierScac()).thenReturn(null);
        when(mockBookingDetail.getState()).thenReturn(testBookingState);
        when(mockBookingDetail.getEnrichedAttributes()).thenReturn(mockEnrichedAttributes);
        when(mockEnrichedAttributes.getMultiVersionAttributes()).thenReturn(mockMultiVersionAttributes);
        when(mockMultiVersionAttributes.getPartyMap()).thenReturn(new HashMap<>());
        when(participantService.getByInttraCompanyId(carrierId)).thenReturn(Optional.of(networkParticipant));

        BookingDetail result = watermillService.createWatermillPayload(mockContract, mockBookingDetail);

        assertThat(result).isNotNull();
        assertThat(result.getCarrierId()).isEqualTo(carrierId);
        assertThat(result.getCarrierName()).isEqualTo(detailCarrierName);
        assertThat(result.getCarrierScac()).isEqualTo(participantScac);
    }

    @Test
    @DisplayName("Should use detail carrierScac and fallback to NetworkParticipant for carrierName when only carrierName is null")
    void shouldMixDetailAndParticipantWhenOnlyCarrierNameIsNull() {
        String carrierId = "CARRIER123";
        String detailCarrierScac = "DSCAC";
        String participantName = "Participant Carrier Name";

        NetworkParticipant networkParticipant = NetworkParticipant.builder()
                .name(participantName)
                .scacCode("PSCAC")
                .build();

        when(mockBookingDetail.getCarrierId()).thenReturn(carrierId);
        when(mockBookingDetail.getCarrierName()).thenReturn(null);
        when(mockBookingDetail.getCarrierScac()).thenReturn(detailCarrierScac);
        when(mockBookingDetail.getState()).thenReturn(testBookingState);
        when(mockBookingDetail.getEnrichedAttributes()).thenReturn(mockEnrichedAttributes);
        when(mockEnrichedAttributes.getMultiVersionAttributes()).thenReturn(mockMultiVersionAttributes);
        when(mockMultiVersionAttributes.getPartyMap()).thenReturn(new HashMap<>());
        when(participantService.getByInttraCompanyId(carrierId)).thenReturn(Optional.of(networkParticipant));

        BookingDetail result = watermillService.createWatermillPayload(mockContract, mockBookingDetail);

        assertThat(result).isNotNull();
        assertThat(result.getCarrierId()).isEqualTo(carrierId);
        assertThat(result.getCarrierName()).isEqualTo(participantName);
        assertThat(result.getCarrierScac()).isEqualTo(detailCarrierScac);
    }

    @Test
    @DisplayName("Should handle when NetworkParticipant is not found and detail has null carrier info")
    void shouldHandleWhenParticipantNotFoundAndDetailHasNullInfo() {
        String carrierId = "CARRIER123";

        when(mockBookingDetail.getCarrierId()).thenReturn(carrierId);
        when(mockBookingDetail.getCarrierName()).thenReturn(null);
        when(mockBookingDetail.getCarrierScac()).thenReturn(null);
        when(mockBookingDetail.getState()).thenReturn(testBookingState);
        when(mockBookingDetail.getEnrichedAttributes()).thenReturn(mockEnrichedAttributes);
        when(mockEnrichedAttributes.getMultiVersionAttributes()).thenReturn(mockMultiVersionAttributes);
        when(mockMultiVersionAttributes.getPartyMap()).thenReturn(new HashMap<>());
        when(participantService.getByInttraCompanyId(carrierId)).thenReturn(Optional.empty());

        BookingDetail result = watermillService.createWatermillPayload(mockContract, mockBookingDetail);

        assertThat(result).isNotNull();
        assertThat(result.getCarrierId()).isEqualTo(carrierId);
        assertThat(result.getCarrierName()).isNull();
        assertThat(result.getCarrierScac()).isNull();
    }
}

