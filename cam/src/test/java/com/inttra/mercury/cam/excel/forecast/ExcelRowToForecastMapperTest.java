package com.inttra.mercury.cam.excel.forecast;

import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.service.external.CarrierServiceServiceClient;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.excel.Result;
import com.inttra.mercury.cam.forecast.model.MultiForecast;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Map;
import java.util.Optional;

import static com.inttra.mercury.cam.core.validation.ErrorMessages.CONTAINER_QUANTITY_INVALID;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.CUSTOMER_ALIAS_IS_REQUIRED;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.NO_CONTAINERS_SCHEDULED;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.POD_IS_REQUIRED;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.POL_IS_REQUIRED;
import static java.util.Arrays.asList;
import static java.util.Collections.singletonMap;
import static org.assertj.core.api.Java6Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class ExcelRowToForecastMapperTest {

    private static final String VALID_CARRIER_SCAC = "SCAC1";

    @Mock
    private GeographyClient geographyClientMock;

    @Mock
    private NetworkParticipantServiceClient networkParticipantClientMock;
    @Mock
    private CarrierServiceServiceClient carrierServiceClientMock;

    private ExcelRowToForecastMapper excelRowToForecastMapper;

    @Before
    public void setUp() {
        given(networkParticipantClientMock.findNetworkParticipantByScac(VALID_CARRIER_SCAC))
                .willReturn(Optional.of(new NetworkParticipant(1, "carrier name", 12345, VALID_CARRIER_SCAC, 1)));

        excelRowToForecastMapper = new ExcelRowToForecastMapper(geographyClientMock, networkParticipantClientMock, carrierServiceClientMock);
    }

    @Test
    public void shouldValidateContainerQuantity() {
        //given
        ForecastExcelRow forecastRow = new ForecastExcelRow();
        Map<String, String> weekYearQuantityMap = singletonMap("198915", "2.4");
        forecastRow.setWeekYearQuantity(weekYearQuantityMap);

        //when
        Result<MultiForecast> processedRecord = excelRowToForecastMapper.convert(forecastRow, 1);

        //then
        assertThat(processedRecord.getErrors()).contains(CONTAINER_QUANTITY_INVALID);
    }

    @Test
    public void shouldValidateAbsenseOfWeeklyQuantities() {
        //given
        ForecastExcelRow forecastRow = new ForecastExcelRow();

        //when
        Result<MultiForecast> processedRecord = excelRowToForecastMapper.convert(forecastRow, 1);

        //then
        assertThat(processedRecord.getErrors()).contains(NO_CONTAINERS_SCHEDULED);
    }

    @Test
    public void shouldValidateEmptyAlias() {
        //given
        ForecastExcelRow forecastRow = new ForecastExcelRow();

        //when
        Result<MultiForecast> processedRecord = excelRowToForecastMapper.convert(forecastRow, 1);

        //then
        assertThat(processedRecord.getErrors()).contains(CUSTOMER_ALIAS_IS_REQUIRED);
    }

    @Test
    public void shouldValidateWrongAlias() {
        //given
        ForecastExcelRow forecastRow = new ForecastExcelRow();
        forecastRow.setCustomerAlias("testalias");

        //when
        Result<MultiForecast> processedRecord = excelRowToForecastMapper.convert(forecastRow, 1);

        //then
        assertThat(processedRecord.getErrors()).contains("Customer alias 'testalias' is invalid.");
    }

    @Test
    public void shouldValidateAPCarrierService() {
        //given
        ForecastExcelRow forecastRow = new ForecastExcelRow();
        ForecastExcelRow.AllocationPreference preference1 = new ForecastExcelRow.AllocationPreference("NAC", VALID_CARRIER_SCAC, "", "", "",
                "someservice1");
        ForecastExcelRow.AllocationPreference preference2 = new ForecastExcelRow.AllocationPreference("NAC", VALID_CARRIER_SCAC, "", "", "",
                "someservice2");
        ForecastExcelRow.AllocationPreference preference3 = new ForecastExcelRow.AllocationPreference("NAC", VALID_CARRIER_SCAC, "", "", "",
                "someservice3");
        forecastRow.setAllocationPreferences(asList(preference1, preference2, preference3));

        //when
        Result<MultiForecast> processedRecord = excelRowToForecastMapper.convert(forecastRow, 1);

        //then
        assertThat(processedRecord.getErrors())
                .contains("'someservice1' is not a service of carrier '" + VALID_CARRIER_SCAC + "'.")
                .contains("'someservice2' is not a service of carrier '" + VALID_CARRIER_SCAC + "'.")
                .contains("'someservice3' is not a service of carrier '" + VALID_CARRIER_SCAC + "'.");
    }

    @Test
    public void shouldValidateAPRateType() {
        //given
        ForecastExcelRow forecastRow = new ForecastExcelRow();
        ForecastExcelRow.AllocationPreference preference1 = new ForecastExcelRow.AllocationPreference("FAC1", VALID_CARRIER_SCAC, "", "", "", "");
        ForecastExcelRow.AllocationPreference preference2 = new ForecastExcelRow.AllocationPreference("FACm", VALID_CARRIER_SCAC, "", "", "", "");
        ForecastExcelRow.AllocationPreference preference3 = new ForecastExcelRow.AllocationPreference("NACp", VALID_CARRIER_SCAC, "", "", "", "");

        forecastRow.setAllocationPreferences(asList(preference1, preference2, preference3));

        //when
        Result<MultiForecast> processedRecord = excelRowToForecastMapper.convert(forecastRow, 1);

        //then
        assertThat(processedRecord.getErrors())
                .contains("Invalid rate type 'FAC1', only FAK or NAC are allowed")
                .contains("Invalid rate type 'FACm', only FAK or NAC are allowed")
                .contains("Invalid rate type 'NACp', only FAK or NAC are allowed");
    }

    @Test
    public void shouldValidateAPCarrierScac() {
        //given
        ForecastExcelRow forecastRow = new ForecastExcelRow();
        ForecastExcelRow.AllocationPreference preference1 = new ForecastExcelRow.AllocationPreference("NAC", "somescac1", "", "", "",
                "");
        ForecastExcelRow.AllocationPreference preference2 = new ForecastExcelRow.AllocationPreference("NAC", "somescac2", "", "", "",
                "");
        ForecastExcelRow.AllocationPreference preference3 = new ForecastExcelRow.AllocationPreference("NAK", "somescac3", "", "", "",
                "");
        forecastRow.setAllocationPreferences(asList(preference1, preference2, preference3));

        //when
        Result<MultiForecast> processedRecord = excelRowToForecastMapper.convert(forecastRow, 1);

        //then
        assertThat(processedRecord.getErrors())
                .contains("Carrier 'somescac1' is invalid.")
                .contains("Carrier 'somescac2' is invalid.")
                .contains("Carrier 'somescac3' is invalid.");
    }

    @Test
    public void shouldValidatePoL() {
        //given
        ForecastExcelRow forecastRow = new ForecastExcelRow();

        //when
        Result<MultiForecast> processedRecord = excelRowToForecastMapper.convert(forecastRow, 1);

        //then
        assertThat(processedRecord.getErrors()).contains(POL_IS_REQUIRED);
    }

    @Test
    public void shouldValidatePoD() {
        //given
        ForecastExcelRow forecastRow = new ForecastExcelRow();

        //when
        Result<MultiForecast> processedRecord = excelRowToForecastMapper.convert(forecastRow, 1);

        //then
        assertThat(processedRecord.getErrors()).contains(POD_IS_REQUIRED);
    }

    @Test
    public void shouldValidateWrongPoL() {
        //given
        ForecastExcelRow forecastRow = new ForecastExcelRow();
        forecastRow.setPortOfLoad("randomPoL");

        //when
        Result<MultiForecast> processedRecord = excelRowToForecastMapper.convert(forecastRow, 1);

        //then
        assertThat(processedRecord.getErrors()).contains("Cannot find Port of Load for given location: 'randomPoL'");
    }

    @Test
    public void shouldValidateWrongPoD() {
        //given
        ForecastExcelRow forecastRow = new ForecastExcelRow();
        forecastRow.setPortOfDischarge("randomPoD");

        //when
        Result<MultiForecast> processedRecord = excelRowToForecastMapper.convert(forecastRow, 1);

        //then
        assertThat(processedRecord.getErrors()).contains("Cannot find Port of Discharge for given location: 'randomPoD'");
    }

}