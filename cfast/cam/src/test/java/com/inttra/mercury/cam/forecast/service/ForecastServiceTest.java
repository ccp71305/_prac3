package com.inttra.mercury.cam.forecast.service;

import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.contract.service.ContractTrackerService;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.forecast.exception.CannotDeleteForecastException;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.persistence.ForecastDao;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.NotFoundException;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.Java6Assertions.assertThat;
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
    public static final int GLOBAL_PARTICIPANT_ID = 10;

    @Mock
    private ForecastDao forecastDao;
    @Mock
    private NetworkParticipantServiceClient networkParticipantServiceClient;
    @Mock
    private ForecastOutboundEnricher forecastOutboundEnricher;
    @Mock
    private ContractTrackerService contractTrackerService;

    @InjectMocks
    private ForecastService forecastService;

    private TenantContext user = TenantContext.builder()
            .globalParticipantId(GLOBAL_PARTICIPANT_ID)
            .companyId(INTTRA_COMPANY_ID)
            .build();

    @Test
    public void find_shouldCallDatabase_withGlobalParticipantId() throws Exception {
        // given
        final int inttraCompanyId = INTTRA_COMPANY_ID;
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

        given(forecastDao.findOne(hash)).willReturn(Optional.of(f1));

        assertThatThrownBy(() -> forecastService.delete(user, hash))
                .isExactlyInstanceOf(NotFoundException.class);

        verify(forecastDao).findOne(hash);
        verifyNoMoreInteractions(forecastDao);
    }

    @Test
    public void shouldNotDeleteNotFoundException() {
        final String hash = "hash";

        given(forecastDao.findOne(hash)).willReturn(Optional.empty());

        assertThatThrownBy(() -> forecastService.delete(user, hash))
                .isExactlyInstanceOf(NotFoundException.class);

        verify(forecastDao).findOne(hash);
        verifyNoMoreInteractions(forecastDao);
    }

    @Test
    public void shouldDeleteForecast() {
        final String hash = "hash";
        final Forecast f1 = createForecast();
        f1.setGlobalParticipantId(GLOBAL_PARTICIPANT_ID);
        f1.setUniqueId(hash);
        f1.setQuantity(123);

        given(forecastDao.findOne(hash)).willReturn(Optional.of(f1));

        forecastService.delete(user, hash);

        verify(forecastDao).delete(hash);
    }

    @Test
    public void shouldNotDeleteForecastWithAllocation() {
        //given
        Forecast forecast = Forecast.builder()
                .uniqueId("UNIQUE")
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .yearAndWeek(201902)
                .details(ForecastDetails.builder().build())
                .allocations(Collections.singletonList(Allocation.builder().quantity(5).build()))
                .build();
        given(forecastDao.findOne(forecast.getUniqueId())).willReturn(Optional.of(forecast));

        //when
        Throwable throwable = catchThrowable(() -> forecastService.delete(user, forecast.getUniqueId()));

        //then
        assertThat(throwable).isInstanceOf(CannotDeleteForecastException.class);
    }

    private Forecast createForecast() {
        final Forecast forecast = new Forecast();
        forecast.setYearAndWeek(201701);
        forecast.setDetails(ForecastDetails.builder().build());
        return forecast;
    }


}