package com.inttra.mercury.booking.carrierspotrates.service;

import com.inttra.mercury.booking.carrierspotrates.dao.SpotRatesDao;
import com.inttra.mercury.booking.carrierspotrates.mapping.MaerskResponseToCanonical;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRates;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Offers;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.config.SpotRateCarrierConfig;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.util.IdGenerator;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

class MaerskApiClientTest {

    private MaerskApiClient client;
    private MaerskResponseToCanonical maerskResponseToCanonical;
    private SpotRatesDao spotRatesDao;
    private Client httpClient;
    private IdGenerator idGenerator;
    private ReferenceDataService referenceDataService;
    private BookingConfig bookingConfig;
    WebTarget target ;
    Invocation.Builder invocationBuilder;

    @BeforeEach
    void setUp() throws IOException {
        maerskResponseToCanonical = mock(MaerskResponseToCanonical.class);
        spotRatesDao = mock(SpotRatesDao.class);
        httpClient = mock(Client.class);
        target = mock(WebTarget.class);
        when(httpClient.target(anyString())).thenReturn(target);
        invocationBuilder = mock(Invocation.Builder.class);
        when(target.request()).thenReturn(invocationBuilder);
        when(invocationBuilder.header(anyString(), any())).thenReturn(invocationBuilder);
        when(invocationBuilder.accept(anyString())).thenReturn(invocationBuilder);
        idGenerator = mock(IdGenerator.class);
        referenceDataService = mock(ReferenceDataService.class);
        bookingConfig = mock(BookingConfig.class);

        client = spy(new MaerskApiClient(maerskResponseToCanonical, spotRatesDao, httpClient, idGenerator, bookingConfig, referenceDataService));
    }

    @Test
    void testGetSpotRates_Success() {
        SpotRateCarrierConfig carrierConfig = mock(SpotRateCarrierConfig.class);
        when(carrierConfig.getSpotRatesURL()).thenReturn("http://test.com");
        when(carrierConfig.getAuthToken()).thenReturn("authToken");
        when(idGenerator.getUniqueId(anyLong(), anyString())).thenReturn("spotRateId");

        Offers offers = mock(Offers.class);
        when(offers.getOffers()).thenReturn(List.of());
        when(client.get(anyString(), any())).thenReturn(Optional.of(offers));

        SpotRates result = client.getSpotRates("inttraCompanyId", "carrierScac", carrierConfig, "2023-01-01", List.of(), "origin", "destination", "en", mock(Audit.class));
        assertThat(result).isNull();
    }

    @Test
    void testGetSpotRates_NullServiceUri() {
        SpotRateCarrierConfig carrierConfig = mock(SpotRateCarrierConfig.class);
        when(carrierConfig.getSpotRatesURL()).thenReturn(null);

        SpotRates result = client.getSpotRates("inttraCompanyId", "carrierScac", carrierConfig, "2023-01-01", List.of(), "origin", "destination", "en", mock(Audit.class));
        assertThat(result).isNull();
    }

    @Test
    void testGetSpotRates_NullAuthToken() {
        SpotRateCarrierConfig carrierConfig = mock(SpotRateCarrierConfig.class);
        when(carrierConfig.getSpotRatesURL()).thenReturn("http://test.com");
        when(carrierConfig.getAuthToken()).thenReturn(null);

        SpotRates result = client.getSpotRates("inttraCompanyId", "carrierScac", carrierConfig, "2023-01-01", List.of(), "origin", "destination", "en", mock(Audit.class));
        assertThat(result).isNull();
    }


    @Test
    void testGetSpotRates_ExceptionHandling() {
        SpotRateCarrierConfig carrierConfig = mock(SpotRateCarrierConfig.class);
        when(carrierConfig.getSpotRatesURL()).thenReturn("http://test.com");
        when(carrierConfig.getAuthToken()).thenReturn("authToken");
        doThrow(new RuntimeException("Test Exception")).when(client).get(anyString(), any());

        assertThrows(RuntimeException.class, () -> {
            client.getSpotRates("inttraCompanyId", "carrierScac", carrierConfig, "2023-01-01", List.of(), "origin", "destination", "en", mock(Audit.class));
        });
    }

    
}