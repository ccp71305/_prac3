package com.inttra.mercury.cam.forecast.service;

import com.inttra.atlantida.id.IdFactory;
import com.inttra.atlantida.id.RandomIdFactory;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.persistence.ForecastDao;
import com.inttra.mercury.cam.forecast.validator.ForecastValidator;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.NotAuthorizedException;
import javax.ws.rs.NotFoundException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.only;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;

@RunWith(MockitoJUnitRunner.class)
public class ForecastServiceTest {

    private static final Integer INTTRA_COMPANY_ID = 12;

    @Mock
    private ForecastDao forecastDao;
    @Mock
    private NetworkParticipantServiceClient networkParticipantServiceClient;
    @Mock
    private ForecastOutboundEnricher forecastOutboundEnricher;
    @Mock
    private ForecastValidator forecastValidatorMock;
    @Mock
    private IdFactory idFactory;

    @InjectMocks
    private ForecastService forecastService;

    private TenantContext user = TenantContext.builder().companyId(INTTRA_COMPANY_ID).build();

    @Before
    public void setUp() {
        given(idFactory.get()).willReturn(new RandomIdFactory().get());
        given(forecastValidatorMock.isValidPeriod(any(Integer.class))).willReturn(true);
    }

    @Test
    public void find_shouldCallDatabase_withGlobalParticipantId() throws Exception {
        // given
        final int inttraCompanyId = 12;
        final Integer globalParticipantId = 101;
        final YearAndWeek from = YearAndWeek.valueOf(201701);
        final YearAndWeek to = YearAndWeek.valueOf(201705);
        given(networkParticipantServiceClient.getGlobalParticipantId(inttraCompanyId))
                .willReturn(globalParticipantId);

        // when
        forecastService.find(inttraCompanyId, from, to);

        // then
        verify(forecastDao, only()).findForecasts(eq(globalParticipantId), eq(from), eq(to));
        verify(forecastOutboundEnricher).enrich(anyList());
    }

    @Test
    public void find_shouldThrowException_andDoNotCallDatabase() throws Exception {
        // given
        final int inttraCompanyId = 12;
        given(networkParticipantServiceClient.getGlobalParticipantId(inttraCompanyId))
                .willThrow(NetworkParticipantNotFoundException.class);

        // when
        assertThatThrownBy(() -> forecastService.find(
                inttraCompanyId,
                YearAndWeek.valueOf(201701),
                YearAndWeek.valueOf(201705)))
                .isExactlyInstanceOf(NetworkParticipantNotFoundException.class);

        // then
        verifyZeroInteractions(forecastDao);
    }

    @Test
    public void shouldNotDeleteUnauthorizedException() {
        final String hash = "hash";
        final Forecast f1 = createForecast();
        f1.setGlobalParticipantId(5);
        f1.setUniqueId(hash);

        InttraPrincipal principal = User.builder().companyId(100).loginName("xiv").build();

        given(forecastDao.findOne(hash)).willReturn(Optional.of(f1));
        given(networkParticipantServiceClient.getGlobalParticipantId(100)).willReturn(10);

        assertThatThrownBy(() -> forecastService.delete(principal, hash))
                .isExactlyInstanceOf(NotAuthorizedException.class);

        verify(forecastDao).findOne(hash);
        verifyNoMoreInteractions(forecastDao);
    }

    @Test
    public void shouldNotDeleteNotFoundException() {
        final String hash = "hash";

        InttraPrincipal principal = User.builder().companyId(100).loginName("xiv").build();

        given(forecastDao.findOne(hash)).willReturn(Optional.empty());
        given(networkParticipantServiceClient.getGlobalParticipantId(100)).willReturn(10);

        assertThatThrownBy(() -> forecastService.delete(principal, hash))
                .isExactlyInstanceOf(NotFoundException.class);

        verify(forecastDao).findOne(hash);
        verifyNoMoreInteractions(forecastDao);
    }

    @Test
    public void shouldDeleteForecastTest() {
        final String hash = "hash";
        final Forecast f1 = createForecast();
        f1.setGlobalParticipantId(10);
        f1.setUniqueId(hash);

        InttraPrincipal principal = User.builder().companyId(100).loginName("xiv").build();

        given(forecastDao.findOne(hash)).willReturn(Optional.of(f1));
        given(networkParticipantServiceClient.getGlobalParticipantId(100)).willReturn(10);

        forecastService.delete(principal, hash);

        verify(forecastDao).delete(hash);
        verifyZeroInteractions(forecastOutboundEnricher);
    }

    private Forecast createForecast() {
        final Forecast forecast = new Forecast();
        forecast.setYearAndWeek(201701);
        forecast.setDetails(ForecastDetails.builder().build());
        return forecast;
    }


}