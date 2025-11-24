package com.inttra.mercury.rates.spot.resource;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.rates.spot.model.canonical.SpotRates;
import com.inttra.mercury.rates.spot.service.SpotRatesService;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SpotRatesResourceTest {

    @Mock
    private SpotRatesService spotRatesService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private InttraPrincipal principal;

    private SpotRatesResource resource;

    @BeforeEach
    void setUp() {
        resource = new SpotRatesResource(spotRatesService);
    }

    @Test
    void getCarrierSpotRateOffers_shouldReturnSpotRates_whenValidParameters() {
        // Given
        String scacs = "MAEU,CMDU";
        String originUnLoc = "USNYC";
        String departureDate = "2025-12-01";
        String destinationUnloc = "CNSHA";
        String containers = "2x40HC";

        List<SpotRates> expectedRates = new ArrayList<>();
        SpotRates rate = new SpotRates();
        expectedRates.add(rate);

        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(spotRatesService.getSpotRateOffersByScac(principal, scacs, originUnLoc, destinationUnloc, departureDate, containers))
                .thenReturn(expectedRates);

        // When
        List<SpotRates> result = resource.getCarrierSpotRateOffers(securityContext, scacs, originUnLoc, departureDate, destinationUnloc, containers);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        verify(spotRatesService).getSpotRateOffersByScac(principal, scacs, originUnLoc, destinationUnloc, departureDate, containers);
    }

    @Test
    void getCarrierSpotRateOffers_shouldHandleNullScacs() {
        // Given
        String originUnLoc = "USNYC";
        String departureDate = "2025-12-01";
        String destinationUnloc = "CNSHA";
        String containers = "2x40HC";

        List<SpotRates> expectedRates = new ArrayList<>();

        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(spotRatesService.getSpotRateOffersByScac(eq(principal), eq(null), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(expectedRates);

        // When
        List<SpotRates> result = resource.getCarrierSpotRateOffers(securityContext, null, originUnLoc, departureDate, destinationUnloc, containers);

        // Then
        assertThat(result).isNotNull();
        verify(spotRatesService).getSpotRateOffersByScac(principal, null, originUnLoc, destinationUnloc, departureDate, containers);
    }

    @Test
    void getCarrierSpotRateOffersByInttraCompanyId_shouldReturnSpotRates() {
        // Given
        String inttraCompanyId = "12345";
        String originUnLoc = "USNYC";
        String departureDate = "2025-12-01";
        String destinationUnloc = "CNSHA";
        String containers = "2x40HC";

        List<SpotRates> expectedRates = new ArrayList<>();
        SpotRates rate = new SpotRates();
        expectedRates.add(rate);

        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(spotRatesService.getSpotRateOffersByInttraCompanyId(principal, inttraCompanyId, originUnLoc, destinationUnloc, departureDate, containers))
                .thenReturn(expectedRates);

        // When
        List<SpotRates> result = resource.getCarrierSpotRateOffersByInttraCompanyId(securityContext, inttraCompanyId, originUnLoc, departureDate, destinationUnloc, containers);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        verify(spotRatesService).getSpotRateOffersByInttraCompanyId(principal, inttraCompanyId, originUnLoc, destinationUnloc, departureDate, containers);
    }

    @Test
    void findByHashKey_shouldReturnSpotRates_whenValidHashKey() {
        // Given
        String hashKey = "abc123";
        List<SpotRates> expectedRates = new ArrayList<>();
        SpotRates rate = new SpotRates();
        expectedRates.add(rate);

        when(spotRatesService.getSpotRateById(hashKey)).thenReturn(expectedRates);

        // When
        List<SpotRates> result = resource.findByHashKey(securityContext, hashKey);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        verify(spotRatesService).getSpotRateById(hashKey);
    }

    @Test
    void findByHashKey_shouldReturnEmptyList_whenNoRatesFound() {
        // Given
        String hashKey = "nonexistent";
        List<SpotRates> expectedRates = new ArrayList<>();

        when(spotRatesService.getSpotRateById(hashKey)).thenReturn(expectedRates);

        // When
        List<SpotRates> result = resource.findByHashKey(securityContext, hashKey);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }
}
