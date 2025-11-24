package com.inttra.mercury.booking.carrierspotrates.resource;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.Container;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SaveSpotRateRef;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRates;
import com.inttra.mercury.booking.carrierspotrates.service.CarrierSpotRatesService;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.util.Json;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CarrierSpotRatesResourceTest {

    @Mock
    private CarrierSpotRatesService mockService;

    @Mock
    private SecurityContext mockSecurityContext;

    @Mock
    private InttraPrincipal mockPrincipal;

    private CarrierSpotRatesResource resource;

    @BeforeEach
    void setUp() {
        resource = new CarrierSpotRatesResource(mockService);
    }

    @Test
    void constructor_shouldInitializeService() {
        // Given & When
        CarrierSpotRatesResource testResource = new CarrierSpotRatesResource(mockService);

        // Then
        assertThat(testResource).isNotNull();
    }

    @Test
    void getCarrierSpotRateOffers_shouldReturnSpotRates_whenValidInputs() {
        // Given
        String inttraCompanyId = "company123";
        String departureDate = "2025-01-15";
        String originUnloc = "USNYC";
        String destinationUnloc = "GBLON";
        String containersJson = "[{\"count\":10,\"isoCode\":\"40DRY\"},{\"count\":5,\"isoCode\":\"20DRY\"}]";
        String scac = "MAEU";

        List<Container> expectedContainers = List.of(
                new Container(10, "40DRY"),
                new Container(5, "20DRY")
        );

        SpotRates expectedSpotRates = SpotRates.builder()
                .spotRateId("spot123")
                .carrierScac(scac)
                .carrierName("Maersk")
                .build();

        when(mockSecurityContext.getUserPrincipal()).thenReturn(mockPrincipal);
        when(mockService.getOffers(
                eq(mockPrincipal),
                eq(inttraCompanyId),
                eq(scac),
                eq(departureDate),
                any(List.class),
                eq(originUnloc),
                eq(destinationUnloc)
        )).thenReturn(expectedSpotRates);

        // When
        SpotRates result = resource.getCarrierSpotRateOffers(
                mockSecurityContext,
                inttraCompanyId,
                departureDate,
                originUnloc,
                destinationUnloc,
                containersJson,
                scac
        );

        // Then
        assertThat(result).isEqualTo(expectedSpotRates);
        
        ArgumentCaptor<List<Container>> containerCaptor = ArgumentCaptor.forClass(List.class);
        verify(mockService).getOffers(
                eq(mockPrincipal),
                eq(inttraCompanyId),
                eq(scac),
                eq(departureDate),
                containerCaptor.capture(),
                eq(originUnloc),
                eq(destinationUnloc)
        );

        List<Container> capturedContainers = containerCaptor.getValue();
        assertThat(capturedContainers).hasSize(2);
        assertThat(capturedContainers.get(0).getCount()).isEqualTo(10);
        assertThat(capturedContainers.get(0).getIsoCode()).isEqualTo("40DRY");
        assertThat(capturedContainers.get(1).getCount()).isEqualTo(5);
        assertThat(capturedContainers.get(1).getIsoCode()).isEqualTo("20DRY");
    }

    @Test
    void getCarrierSpotRateOffers_shouldReturnSpotRates_whenNullScac() {
        // Given
        String inttraCompanyId = "company123";
        String departureDate = "2025-01-15";
        String originUnloc = "USNYC";
        String destinationUnloc = "GBLON";
        String containersJson = "[{\"count\":10,\"isoCode\":\"40DRY\"}]";

        SpotRates expectedSpotRates = SpotRates.builder()
                .spotRateId("spot123")
                .build();

        when(mockSecurityContext.getUserPrincipal()).thenReturn(mockPrincipal);
        when(mockService.getOffers(
                eq(mockPrincipal),
                eq(inttraCompanyId),
                eq(null),
                eq(departureDate),
                any(List.class),
                eq(originUnloc),
                eq(destinationUnloc)
        )).thenReturn(expectedSpotRates);

        // When
        SpotRates result = resource.getCarrierSpotRateOffers(
                mockSecurityContext,
                inttraCompanyId,
                departureDate,
                originUnloc,
                destinationUnloc,
                containersJson,
                null
        );

        // Then
        assertThat(result).isEqualTo(expectedSpotRates);
        verify(mockService).getOffers(
                eq(mockPrincipal),
                eq(inttraCompanyId),
                eq(null),
                eq(departureDate),
                any(List.class),
                eq(originUnloc),
                eq(destinationUnloc)
        );
    }

    @Test
    void getCarrierSpotRateOffers_shouldThrowIllegalArgumentException_whenInvalidJsonFormat() {
        // Given
        String inttraCompanyId = "company123";
        String departureDate = "2025-01-15";
        String originUnloc = "USNYC";
        String destinationUnloc = "GBLON";
        String invalidContainersJson = "invalid-json-format";
        String scac = "MAEU";

        when(mockSecurityContext.getUserPrincipal()).thenReturn(mockPrincipal);

        // When & Then
        assertThatThrownBy(() -> resource.getCarrierSpotRateOffers(
                mockSecurityContext,
                inttraCompanyId,
                departureDate,
                originUnloc,
                destinationUnloc,
                invalidContainersJson,
                scac
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Container JSON String is invalid");
    }

    @Test
    void getCarrierSpotRateOffers_shouldThrowIllegalArgumentException_whenMalformedJson() {
        // Given
        String inttraCompanyId = "company123";
        String departureDate = "2025-01-15";
        String originUnloc = "USNYC";
        String destinationUnloc = "GBLON";
        String malformedJson = "[{\"count\":\"not-a-number\",\"isoCode\":\"40DRY\"}]";
        String scac = "MAEU";

        when(mockSecurityContext.getUserPrincipal()).thenReturn(mockPrincipal);

        // When & Then
        assertThatThrownBy(() -> resource.getCarrierSpotRateOffers(
                mockSecurityContext,
                inttraCompanyId,
                departureDate,
                originUnloc,
                destinationUnloc,
                malformedJson,
                scac
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Container JSON String is invalid");
    }

    @Test
    void getCarrierSpotRateOffers_shouldHandleEmptyContainersList() {
        // Given
        String inttraCompanyId = "company123";
        String departureDate = "2025-01-15";
        String originUnloc = "USNYC";
        String destinationUnloc = "GBLON";
        String containersJson = "[]";
        String scac = "MAEU";

        SpotRates expectedSpotRates = SpotRates.builder()
                .spotRateId("spot123")
                .build();

        when(mockSecurityContext.getUserPrincipal()).thenReturn(mockPrincipal);
        when(mockService.getOffers(
                eq(mockPrincipal),
                eq(inttraCompanyId),
                eq(scac),
                eq(departureDate),
                any(List.class),
                eq(originUnloc),
                eq(destinationUnloc)
        )).thenReturn(expectedSpotRates);

        // When
        SpotRates result = resource.getCarrierSpotRateOffers(
                mockSecurityContext,
                inttraCompanyId,
                departureDate,
                originUnloc,
                destinationUnloc,
                containersJson,
                scac
        );

        // Then
        assertThat(result).isEqualTo(expectedSpotRates);
        
        ArgumentCaptor<List<Container>> containerCaptor = ArgumentCaptor.forClass(List.class);
        verify(mockService).getOffers(
                eq(mockPrincipal),
                eq(inttraCompanyId),
                eq(scac),
                eq(departureDate),
                containerCaptor.capture(),
                eq(originUnloc),
                eq(destinationUnloc)
        );

        assertThat(containerCaptor.getValue()).isEmpty();
    }

    @Test
    void getCarrierSpotRateOffers_shouldHandleSingleContainer() {
        // Given
        String inttraCompanyId = "company123";
        String departureDate = "2025-01-15";
        String originUnloc = "USNYC";
        String destinationUnloc = "GBLON";
        String containersJson = "[{\"count\":15,\"isoCode\":\"45HC\"}]";
        String scac = "MAEU";

        SpotRates expectedSpotRates = SpotRates.builder()
                .spotRateId("spot123")
                .build();

        when(mockSecurityContext.getUserPrincipal()).thenReturn(mockPrincipal);
        when(mockService.getOffers(any(), anyString(), anyString(), anyString(), any(), anyString(), anyString()))
                .thenReturn(expectedSpotRates);

        // When
        SpotRates result = resource.getCarrierSpotRateOffers(
                mockSecurityContext,
                inttraCompanyId,
                departureDate,
                originUnloc,
                destinationUnloc,
                containersJson,
                scac
        );

        // Then
        assertThat(result).isEqualTo(expectedSpotRates);
    }

    @Test
    void saveSpotRateLinkToInttraReference_shouldReturnTrue_whenSuccessful() {
        // Given
        SaveSpotRateRef saveSpotRateRef = SaveSpotRateRef.builder()
                .inttraReference("REF123")
                .spotRateId("SPOT456")
                .priceId("PRICE789")
                .carrierId("CARRIER001")
                .build();

        when(mockSecurityContext.getUserPrincipal()).thenReturn(mockPrincipal);
        when(mockPrincipal.getId()).thenReturn("user123");
        when(mockService.saveSpotRateLinkToInttraReference(any(Audit.class), eq(saveSpotRateRef)))
                .thenReturn(true);

        // When
        boolean result = resource.saveSpotRateLinkToInttraReference(mockSecurityContext, saveSpotRateRef);

        // Then
        assertThat(result).isTrue();
        
        ArgumentCaptor<Audit> auditCaptor = ArgumentCaptor.forClass(Audit.class);
        verify(mockService).saveSpotRateLinkToInttraReference(auditCaptor.capture(), eq(saveSpotRateRef));
        
        Audit capturedAudit = auditCaptor.getValue();
        assertThat(capturedAudit).isNotNull();
        assertThat(capturedAudit.getCreatedById()).isEqualTo("user123");
    }

    @Test
    void saveSpotRateLinkToInttraReference_shouldReturnFalse_whenServiceFails() {
        // Given
        SaveSpotRateRef saveSpotRateRef = SaveSpotRateRef.builder()
                .inttraReference("REF123")
                .spotRateId("SPOT456")
                .priceId("PRICE789")
                .carrierId("CARRIER001")
                .build();

        when(mockSecurityContext.getUserPrincipal()).thenReturn(mockPrincipal);
        when(mockService.saveSpotRateLinkToInttraReference(any(Audit.class), eq(saveSpotRateRef)))
                .thenReturn(false);

        // When
        boolean result = resource.saveSpotRateLinkToInttraReference(mockSecurityContext, saveSpotRateRef);

        // Then
        assertThat(result).isFalse();
        verify(mockService).saveSpotRateLinkToInttraReference(any(Audit.class), eq(saveSpotRateRef));
    }

    @Test
    void saveSpotRateLinkToInttraReference_shouldCreateAuditWithUserPrincipal() {
        // Given
        User userPrincipal = new User();
        userPrincipal.setId("user999");
        userPrincipal.setCompanyId(999);
        
        SaveSpotRateRef saveSpotRateRef = SaveSpotRateRef.builder()
                .inttraReference("REF123")
                .spotRateId("SPOT456")
                .build();

        when(mockSecurityContext.getUserPrincipal()).thenReturn(userPrincipal);
        when(mockService.saveSpotRateLinkToInttraReference(any(Audit.class), eq(saveSpotRateRef)))
                .thenReturn(true);

        // When
        boolean result = resource.saveSpotRateLinkToInttraReference(mockSecurityContext, saveSpotRateRef);

        // Then
        assertThat(result).isTrue();
        
        ArgumentCaptor<Audit> auditCaptor = ArgumentCaptor.forClass(Audit.class);
        verify(mockService).saveSpotRateLinkToInttraReference(auditCaptor.capture(), eq(saveSpotRateRef));
        
        assertThat(auditCaptor.getValue().getCreatedById()).isEqualTo("user999");
    }

    @Test
    void isSpotRateBooking_shouldReturnSpotRates_whenBookingExists() {
        // Given
        String inttraReference = "REF123456";
        SpotRates expectedSpotRates = SpotRates.builder()
                .spotRateId("spot789")
                .carrierScac("MAEU")
                .carrierName("Maersk")
                .build();

        when(mockService.isSpotRateBooking(inttraReference)).thenReturn(expectedSpotRates);

        // When
        SpotRates result = resource.isSpotRateBooking(mockSecurityContext, inttraReference);

        // Then
        assertThat(result).isEqualTo(expectedSpotRates);
        verify(mockService).isSpotRateBooking(inttraReference);
    }

    @Test
    void isSpotRateBooking_shouldReturnNull_whenBookingNotFound() {
        // Given
        String inttraReference = "REF999999";

        when(mockService.isSpotRateBooking(inttraReference)).thenReturn(null);

        // When
        SpotRates result = resource.isSpotRateBooking(mockSecurityContext, inttraReference);

        // Then
        assertThat(result).isNull();
        verify(mockService).isSpotRateBooking(inttraReference);
    }

    @Test
    void isSpotRateBooking_shouldReturnNull_whenNotSpotRateBooking() {
        // Given
        String inttraReference = "REGULAR_BOOKING_REF";

        when(mockService.isSpotRateBooking(inttraReference)).thenReturn(null);

        // When
        SpotRates result = resource.isSpotRateBooking(mockSecurityContext, inttraReference);

        // Then
        assertThat(result).isNull();
        verify(mockService).isSpotRateBooking(inttraReference);
    }
}
