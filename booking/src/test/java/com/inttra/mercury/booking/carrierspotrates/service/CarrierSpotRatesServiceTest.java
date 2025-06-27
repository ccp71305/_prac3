package com.inttra.mercury.booking.carrierspotrates.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.carrierspotrates.dao.SpotRatesDao;
import com.inttra.mercury.booking.carrierspotrates.dao.SpotRatesToInttraRefDao;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.Container;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.Price;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SaveSpotRateRef;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.Schedule;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.ScheduleRate;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRates;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRatesDetail;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRatesToInttraRefDetail;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.config.SpotRateCarrierConfig;
import com.inttra.mercury.booking.config.SpotRateConfig;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.preferences.SpotRatePreference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CarrierSpotRatesServiceTest {

    @Mock
    private BookingConfig bookingConfig;
    @Mock
    private NetworkParticipantService networkParticipantService;
    @Mock
    private MaerskApiClient maerskApiClient;
    @Mock
    private SpotRatesToInttraRefDao spotRatesToInttraRefDao;
    @Mock
    private SpotRatesDao spotRatesDao;
    @Mock
    private SpotRatePreference spotRatePreference;
    @Mock
    private SpotRateConfig spotRateConfig;
    @Mock
    private Audit audit;
    @Mock
    private SaveSpotRateRef spotRateRef;
    @Mock
    private InttraPrincipal actor;
    @Mock
    private User user;
    @Mock
    private SpotRates spotRates;
    @Mock
    private SpotRateCarrierConfig carrierConfig;
    @Mock
    private NetworkParticipant networkParticipant;
    @Mock
    private SpotRatesDetail spotRatesDetail;
    @Mock
    private ScheduleRate scheduleRate;
    @Mock
    private Price price;

    private CarrierSpotRatesService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(bookingConfig.getSpotRatesConfig()).thenReturn(spotRateConfig);
        service = new CarrierSpotRatesService(bookingConfig, networkParticipantService, maerskApiClient,
                spotRatesToInttraRefDao, spotRatesDao, spotRatePreference);
    }

    @Test
    void testGetOffers_BlankCarrierScac_NetworkParticipantFound() {
        when(networkParticipantService.getByInttraCompanyId("cid")).thenReturn(Optional.of(networkParticipant));
        when(networkParticipant.getScacCode()).thenReturn("SCAC");
        mockSpotRateConfig(true, true, true);
        when(spotRatePreference.isSpotRateBookingAllowed(any(), any())).thenReturn(true);
        when(maerskApiClient.getSpotRates(any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(spotRates);

        SpotRates result = service.getOffers(actor, "cid", "", "2023-01-01", List.of(), "O", "D");
        assertThat(result).isEqualTo(spotRates);
    }

    @Test
    void testGetOffers_BlankCarrierScac_NetworkParticipantNotFound() {
        when(networkParticipantService.getByInttraCompanyId("cid")).thenReturn(Optional.empty());
        SpotRates result = service.getOffers(actor, "cid", "", "2023-01-01", List.of(), "O", "D");
        assertThat(result).isNull();
    }

    @Test
    void testGetOffers_NotSpotRate() {
        when(spotRateConfig.isSpotRatesEnabled()).thenReturn(false);
        SpotRates result = service.getOffers(actor, "cid", "SCAC", "2023-01-01", List.of(), "O", "D");
        assertThat(result).isNull();
    }

    @Test
    void testGetOffers_ActorIsUser() {
        when(spotRateConfig.isSpotRatesEnabled()).thenReturn(true);
        when(spotRateConfig.getCarrierScacWithIntegration()).thenReturn(Map.of("SCAC", "MAERSK"));
        when(spotRateConfig.getIntegrationConfig()).thenReturn(Map.of("MAERSK", carrierConfig));
        when(spotRatePreference.isSpotRateBookingAllowed(any(), any())).thenReturn(true);
        when(actor.getCompanyId()).thenReturn(12345);
        when(maerskApiClient.getSpotRates(any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(spotRates);

        User user = mock(User.class);
        when(user.getPreferredLanguage()).thenReturn("en");
        SpotRates result = service.getOffers(user, "cid", "SCAC", "2023-01-01", List.of(), "O", "D");
        assertThat(result).isEqualTo(spotRates);
    }

    @Test
    void testCallCarrierService_IntegrationNull() {
        SpotRates result = invokeCallCarrierService(null, "SCAC", null, null, "2023-01-01", List.of(), "O", "D", "", audit);
        assertThat(result).isNull();
    }

    @Test
    void testCallCarrierService_IntegrationNotMaersk() {
        SpotRates result = invokeCallCarrierService("cid", "SCAC", carrierConfig, "OTHER", "2023-01-01", List.of(), "O", "D", "", audit);
        assertThat(result).isNull();
    }

    @Test
    void testCallCarrierService_IntegrationMaersk() {
        when(maerskApiClient.getSpotRates(any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(spotRates);
        SpotRates result = invokeCallCarrierService("cid", "SCAC", carrierConfig, "MAERSK", "2023-01-01", List.of(), "O", "D", "", audit);
        assertThat(result).isEqualTo(spotRates);
    }

    @Test
    void testSaveSpotRateLinkToInttraReference_Success() {
        when(spotRateRef.getInttraReference()).thenReturn("ref");
        when(spotRateRef.getSpotRateId()).thenReturn("sid");
        when(spotRateRef.getCarrierId()).thenReturn("cid");
        when(spotRateRef.getPriceId()).thenReturn("pid");
        when(audit.getCreatedById()).thenReturn("booker");
        boolean result = service.saveSpotRateLinkToInttraReference(audit, spotRateRef);
        assertThat(result).isTrue();
        verify(spotRatesToInttraRefDao).saveSpotRatesToInttraRef("ref", audit, "sid", "cid", "pid");
    }

    @Test
    void testSaveSpotRateLinkToInttraReference_Exception() {
        doThrow(new RuntimeException("fail")).when(spotRatesToInttraRefDao)
                .saveSpotRatesToInttraRef(any(), any(), any(), any(), any());
        when(spotRateRef.getInttraReference()).thenReturn("ref");
        when(spotRateRef.getSpotRateId()).thenReturn("sid");
        when(spotRateRef.getCarrierId()).thenReturn("cid");
        when(spotRateRef.getPriceId()).thenReturn("pid");
        boolean result = service.saveSpotRateLinkToInttraReference(audit, spotRateRef);
        assertThat(result).isFalse();
    }

    @Test
    void testIsSpotRateBooking_Found() {
        SpotRatesToInttraRefDetail detail = mock(SpotRatesToInttraRefDetail.class);
        when(detail.getSpotRateId()).thenReturn("sid");
        when(detail.getPriceId()).thenReturn("pid");
        when(spotRatesToInttraRefDao.findByInttraReference("ref")).thenReturn(List.of(detail));
        when(spotRatesDao.findBySpotRateId("sid")).thenReturn(List.of(spotRatesDetail));
        when(spotRatesDetail.getSpotRates()).thenReturn(spotRates);
        when(spotRates.getScheduleRates()).thenReturn(List.of(scheduleRate));
        when(scheduleRate.getPrices()).thenReturn(List.of(price));
        when(price.getPriceId()).thenReturn("pid");
        when(scheduleRate.getSchedule()).thenReturn(mock(Schedule.class));
        // Mock builder
        ScheduleRate.ScheduleRateBuilder builder = mock(ScheduleRate.ScheduleRateBuilder.class);
        when(builder.schedule(any())).thenReturn(builder);
        when(builder.prices(any())).thenReturn(builder);
        when(builder.build()).thenReturn(scheduleRate);

        SpotRates result = service.isSpotRateBooking("ref");
        assertThat(result).isEqualTo(spotRates);
    }

    @Test
    void testIsSpotRateBooking_NotFound() {
        when(spotRatesToInttraRefDao.findByInttraReference("ref")).thenReturn(null);
        SpotRates result = service.isSpotRateBooking("ref");
        assertThat(result).isNull();

        when(spotRatesToInttraRefDao.findByInttraReference("ref")).thenReturn(Collections.emptyList());
        result = service.isSpotRateBooking("ref");
        assertThat(result).isNull();

        SpotRatesToInttraRefDetail detail = mock(SpotRatesToInttraRefDetail.class);
        when(spotRatesToInttraRefDao.findByInttraReference("ref")).thenReturn(List.of(detail));
        when(detail.getSpotRateId()).thenReturn("sid");
        when(spotRatesDao.findBySpotRateId("sid")).thenReturn(null);
        result = service.isSpotRateBooking("ref");
        assertThat(result).isNull();

        when(spotRatesDao.findBySpotRateId("sid")).thenReturn(Collections.emptyList());
        result = service.isSpotRateBooking("ref");
        assertThat(result).isNull();

        when(spotRatesDao.findBySpotRateId("sid")).thenReturn(List.of(spotRatesDetail));
        when(spotRatesDetail.getSpotRates()).thenReturn(spotRates);
        when(spotRates.getScheduleRates()).thenReturn(Collections.emptyList());
        result = service.isSpotRateBooking("ref");
        assertThat(result).isNull();
    }

    @Test
    void testIsSpotRateBooking_Exception() {
        when(spotRatesToInttraRefDao.findByInttraReference("ref")).thenThrow(new RuntimeException("fail"));
        SpotRates result = service.isSpotRateBooking("ref");
        assertThat(result).isNull();
    }

    @Test
    void testIsSpotRate_Exception() {
        when(spotRateConfig.isSpotRatesEnabled()).thenThrow(new RuntimeException("fail"));
        boolean result = invokeIsSpotRate("cid", "bid", "scac");
        assertThat(result).isFalse();
    }

    // --- Helpers ---

    private void mockSpotRateConfig(boolean enabled, boolean hasIntegration, boolean containsKey) {
        when(spotRateConfig.isSpotRatesEnabled()).thenReturn(enabled);
        Map<String, String> map = containsKey ? Map.of("SCAC", "MAERSK") : Map.of();
        when(spotRateConfig.getCarrierScacWithIntegration()).thenReturn(map);
        Map<String, SpotRateCarrierConfig> integrationMap = hasIntegration ? Map.of("MAERSK", carrierConfig) : Map.of();
        when(spotRateConfig.getIntegrationConfig()).thenReturn(integrationMap);
    }

    // Use reflection to call private method for coverage
    private SpotRates invokeCallCarrierService(String inttraCompanyId, String scac, SpotRateCarrierConfig carrierConfig,
                                               String integration, String departureDate, List<Container> containers,
                                               String originUnloc, String destinationUnloc, String preferredLanguage, Audit audit) {
        try {
            var m = CarrierSpotRatesService.class.getDeclaredMethod("callCarrierService", String.class, String.class, SpotRateCarrierConfig.class,
                    String.class, String.class, List.class, String.class, String.class, String.class, Audit.class);
            m.setAccessible(true);
            return (SpotRates) m.invoke(service, inttraCompanyId, scac, carrierConfig, integration, departureDate, containers, originUnloc, destinationUnloc, preferredLanguage, audit);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private boolean invokeIsSpotRate(String carrierId, String bookerId, String carrierScac) {
        try {
            var m = CarrierSpotRatesService.class.getDeclaredMethod("isSpotRate", String.class, String.class, String.class);
            m.setAccessible(true);
            return (boolean) m.invoke(service, carrierId, bookerId, carrierScac);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}