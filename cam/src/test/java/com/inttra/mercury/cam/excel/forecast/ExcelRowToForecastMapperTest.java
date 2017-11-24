package com.inttra.mercury.cam.excel.forecast;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.service.external.CarrierServiceServiceClient;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Map;

import static com.inttra.mercury.cam.core.validation.ErrorMessages.CONTAINER_QUANTITY_INVALID;
import static java.util.Collections.singletonMap;
import static org.assertj.core.api.Java6Assertions.assertThat;
import static org.assertj.core.api.Java6Assertions.catchThrowable;

@RunWith(MockitoJUnitRunner.class)
public class ExcelRowToForecastMapperTest {

    @Mock
    private GeographyClient geographyClientMock;

    @Mock
    private NetworkParticipantServiceClient networkParticipantClientMock;
    @Mock
    private CarrierServiceServiceClient carrierServiceClientMock;
    @Mock
    private User userMock;

    private ExcelRowToForecastMapper excelRowToForecastMapper;

    @Before
    public void setUp() {
        excelRowToForecastMapper = new ExcelRowToForecastMapper(geographyClientMock, networkParticipantClientMock, carrierServiceClientMock);
    }

    @Test
    public void shouldValidateContainerQuantity() {
        //given
        ForecastExcelRow forecastRow = new ForecastExcelRow();
        Map<String, String> weekYearQuantityMap = singletonMap("Wk 15, 1989", "2.4");
        forecastRow.setWeekYearQuantity(weekYearQuantityMap);

        //when
        Throwable throwable = catchThrowable(() -> excelRowToForecastMapper.convert(forecastRow, userMock));

        //then
        assertThat(throwable).hasMessage(CONTAINER_QUANTITY_INVALID);
    }

}