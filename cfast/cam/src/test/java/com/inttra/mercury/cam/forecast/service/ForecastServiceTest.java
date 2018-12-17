package com.inttra.mercury.cam.forecast.service;

import com.google.common.collect.ImmutableList;
import com.inttra.atlantida.id.IdFactory;
import com.inttra.atlantida.id.RandomIdFactory;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.contract.service.ContractTrackerService;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.validation.ValidationException;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.model.ForecastExternalData;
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
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.inttra.mercury.cam.core.validation.ErrorMessages.QUANTITIES_FOR_PAST_PERIOD_ARE_NOT_ALLOWED;
import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.only;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;

@RunWith(MockitoJUnitRunner.class)
public class ForecastServiceTest {

    private static final Integer INTTRA_COMPANY_ID = 12;
    
    @Mock
    private ForecastDao forecastDao;
    @Mock
    private AuditService auditService;
    @Mock
    private NetworkParticipantServiceClient networkParticipantServiceClient;
    @Mock
    private ForecastExternalDataReceiver forecastExternalDataReceiver;
    @Mock
    private ForecastExternalDataValidator forecastExternalDataValidator;
    @Mock
    private ForecastEnricher forecastEnricher;
    @Mock
    private ContractTrackerService contractTrackerService;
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
    public void save_shouldFetchForExternalForecastData_andValidateItBeforeSave() throws Exception {
        // given
        final ForecastExternalData externalData = ForecastExternalData.builder().build();
        final Forecast f1 = createForecast();
        final Forecast f2 = createForecast();
        final List<Forecast> forecasts = ImmutableList.of(f1, f2);
        given(forecastExternalDataReceiver.getForecastExternalData(any(), any()))
                .willReturn(externalData);

        // when
        forecastService.save(user, forecasts);

        // then
        verify(forecastExternalDataReceiver).getForecastExternalData(any(), any());
        verify(forecastExternalDataValidator).validate(any(), eq(externalData));
        verify(forecastEnricher, times(2)).enrichWithExternalData(any(), eq(externalData));
        verify(forecastDao).saveAll(any());
        verify(forecastOutboundEnricher).enrich(anyList());
    }

    @Test
    public void save_shouldNotSaveForecast_ifErrorWhileGettingExternalData() throws Exception {
        // given
        final Forecast f1 = createForecast();
        final Forecast f2 = createForecast();
        final List<Forecast> forecasts = ImmutableList.of(f1, f2);
        given(forecastExternalDataReceiver.getForecastExternalData(any(), any()))
                .willThrow(NetworkParticipantNotFoundException.class);

        // when
        assertThatThrownBy(() -> forecastService.save(user, forecasts))
                .isExactlyInstanceOf(NetworkParticipantNotFoundException.class);

        // then
        verifyZeroInteractions(forecastExternalDataValidator);
        verifyZeroInteractions(auditService);
        verifyZeroInteractions(forecastEnricher);
        verifyZeroInteractions(forecastDao);
    }

    @Test
    public void save_shouldNotSaveForecast_ifValidationExceptionsFound() throws Exception {
        // given
        final Forecast f1 = createForecast();
        final Forecast f2 = createForecast();
        final List<Forecast> forecasts = ImmutableList.of(f1, f2);
        given(forecastExternalDataReceiver.getForecastExternalData(any(), any()))
                .willReturn(ForecastExternalData.builder().build());
        willThrow(ValidationException.class).given(forecastExternalDataValidator).validate(any(), any());

        // when
        assertThatThrownBy(() -> forecastService.save(user, forecasts))
                .isExactlyInstanceOf(ValidationException.class);

        // then
        verifyZeroInteractions(forecastEnricher);
        verifyZeroInteractions(auditService);
        verifyZeroInteractions(forecastDao);
    }

    @Test
    public void save_shouldNotSaveForecast_ifValidationPeriodIsInvalid() throws Exception {
        // given
        given(forecastValidatorMock.isValidPeriod(any(Integer.class))).willReturn(false);

        // when
        Throwable throwable = catchThrowable(() -> forecastService.save(user, singletonList(createForecast())));

        // then
        assertThat(throwable.getMessage()).contains(QUANTITIES_FOR_PAST_PERIOD_ARE_NOT_ALLOWED);
        verifyZeroInteractions(forecastDao);
    }

    @Test
    public void save_shouldNotSaveForecast_ifContractHasExpired() {
        //given
        willThrow(new ValidationException(ImmutableList.of())).given(forecastExternalDataValidator).validateOnExpiration(any(), any());

        final ForecastExternalData externalData = ForecastExternalData.builder().build();
        given(forecastExternalDataReceiver.getForecastExternalData(any(), any()))
                .willReturn(externalData);

        //when
        Throwable throwable = catchThrowable(() -> forecastService.save(user, singletonList(createForecast())));

        //then
        assertThat(throwable).isInstanceOf(ValidationException.class);
        verifyZeroInteractions(forecastDao);
        verify(forecastExternalDataValidator).validateOnExpiration(any(), any());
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