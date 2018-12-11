package com.inttra.mercury.cam.excel.forecast;

import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.excel.Result;
import com.inttra.mercury.cam.excel.forecast.mapper.ForecastDetailsMapper;
import com.inttra.mercury.cam.excel.forecast.mapper.MultiForecastMapper;
import com.inttra.mercury.cam.excel.forecast.mapper.QuantitiesMapper;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.model.MultiForecast;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static com.inttra.mercury.cam.core.service.message.ErrorString.wrap;
import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class MultiForecastMapperTest {

    @Mock
    private ForecastDetailsMapper forecastDetailsMapperMock;
    @Mock
    private QuantitiesMapper quantitiesMapperMock;
    @Mock
    private TenantContext userMock;

    @InjectMocks
    private MultiForecastMapper multiForecastMapper;

    @Test
    public void shouldReturnErrorsIfForecastDetailsMappingFailed() {
        //given
        String errorMessage = "failed to map details";
        given(forecastDetailsMapperMock.map(any(), any(), eq(userMock))).willReturn(Result.failure(wrap(errorMessage)));
        given(quantitiesMapperMock.map(any(), any(), eq(userMock))).willReturn(Result.success(emptyList()));

        //when
        Result<MultiForecast> actual = multiForecastMapper.map(null, null, userMock);

        //then
        assertThat(actual.getErrors()).containsExactly(wrap(errorMessage));

    }

    @Test
    public void shouldReturnErrorsIfWeeklyQuantitiesMappingFailed() {
        //given
        String errorMessage = "failed to map quantities";
        given(forecastDetailsMapperMock.map(any(), any(), eq(userMock))).willReturn(Result.success(new ForecastDetails()));
        given(quantitiesMapperMock.map(any(), any(), eq(userMock))).willReturn(Result.failure(wrap(errorMessage)));

        //when
        Result<MultiForecast> actual = multiForecastMapper.map(null, null, userMock);

        //then
        assertThat(actual.getErrors()).containsExactly(wrap(errorMessage));
    }

    @Test
    public void shouldReturnMappingResult() {
        //given
        given(forecastDetailsMapperMock.map(any(), any(), eq(userMock))).willReturn(Result.success(new ForecastDetails()));
        given(quantitiesMapperMock.map(any(), any(), eq(userMock))).willReturn(Result.success(emptyList()));

        //when
        Result<MultiForecast> actual = multiForecastMapper.map(null, null, userMock);

        //then
        assertThat(actual.getErrors()).isEmpty();
        assertThat(actual.isPresent()).isTrue();
        assertThat(actual.get()).isNotNull();
    }

}