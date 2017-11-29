package com.inttra.mercury.cam.forecast.service;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.excel.Cell;
import com.inttra.mercury.cam.excel.ExcelConversionException;
import com.inttra.mercury.cam.excel.ExcelRowsThresholdExceeded;
import com.inttra.mercury.cam.excel.ExcelWorkbook;
import com.inttra.mercury.cam.excel.ExcelWorksheet;
import com.inttra.mercury.cam.excel.ImportResult;
import com.inttra.mercury.cam.excel.forecast.ExcelRowToForecastMapper;
import com.inttra.mercury.cam.excel.forecast.ForecastRecordParser;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.model.MultiForecast;
import com.inttra.mercury.cam.forecast.model.WeeklyQuantity;
import com.inttra.mercury.cam.forecast.persistence.ForecastDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static com.inttra.mercury.cam.core.validation.ErrorMessages.INTERNAL_ERROR;
import static java.util.Arrays.asList;
import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Java6Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;


@RunWith(MockitoJUnitRunner.class)
public class ForecastImportServiceTest {

    @Mock
    private ForecastDao forecastDaoMock;
    @Mock
    private AuditService auditServiceMock;
    @Mock
    private ForecastImportService forecastImportService;
    @Mock
    private ExcelRowToForecastMapper forecastMapperMock;
    @Mock
    private ForecastEnricher forecastEnricherMock;
    @Mock
    private ForecastExternalDataValidator externalDataValidatorMock;
    @Mock
    private ForecastExternalDataReceiver externalDataReceiverMock;
    @Mock
    private ForecastRecordParser recordParserMock;

    @Before
    public void setUp() {
        forecastImportService = new ForecastImportService(forecastDaoMock, auditServiceMock, forecastMapperMock, forecastEnricherMock, externalDataValidatorMock, externalDataReceiverMock, recordParserMock);
    }

    @Test
    public void shouldNotAllowToImportMoreThanThousandRows() {
        //given
        ExcelWorkbook workbook = new ExcelWorkbook();
        ExcelWorksheet worksheet = new ExcelWorksheet();
        List<List<Cell>> rows = createFilledRows(1001);
        worksheet.setCells(rows);
        workbook.setWorksheets(singletonList(worksheet));

        //when
        Throwable throwable = catchThrowable(() -> forecastImportService.importForecasts(workbook, null));

        //then
        assertThat(throwable)
                .isInstanceOf(ExcelRowsThresholdExceeded.class)
                .hasMessageContaining("allowed 1000, but was 1001");
    }

    @Test
    public void shouldCatchExceptionsWhileParsingRawData() {
        //given
        ExcelWorkbook workbook = createFilledWorkbook();
        willThrow(new RuntimeException("Some message")).given(recordParserMock).parse(any(), any());

        //when
        ImportResult importResult = forecastImportService.importForecasts(workbook, User.builder().build());

        //then
        assertThat(importResult.getValidationErrors())
                .containsKey(2)
                .containsValue(singletonList(INTERNAL_ERROR));
    }

    @Test
    public void shouldCatchExceptionsWhileConvertingToMultiforecast() {
        //given
        ExcelWorkbook workbook = createFilledWorkbook();
        willThrow(new RuntimeException("Some message")).given(forecastMapperMock).convert(any(), any());

        //when
        ImportResult importResult = forecastImportService.importForecasts(workbook, User.builder().build());

        //then
        assertThat(importResult.getValidationErrors())
                .containsKey(2)
                .containsValue(singletonList(INTERNAL_ERROR));
    }

    @Test
    public void shouldCatchSpecificExceptionsWhileParsingRawData() {
        //given
        ExcelWorkbook workbook = createFilledWorkbook();
        willThrow(new ExcelConversionException("Detailed error message")).given(recordParserMock).parse(any(), any());

        //when
        ImportResult importResult = forecastImportService.importForecasts(workbook, User.builder().build());

        //then
        assertThat(importResult.getValidationErrors())
                .containsKey(2)
                .containsValue(singletonList("Detailed error message"));
    }

    @Test
    public void shouldCatchSpecificExceptionsWhileConvertingToMultiforecast() {
        //given
        ExcelWorkbook workbook = createFilledWorkbook();
        willThrow(new ExcelConversionException("Detailed error message")).given(forecastMapperMock).convert(any(), any());

        //when
        ImportResult importResult = forecastImportService.importForecasts(workbook, User.builder().build());

        //then
        assertThat(importResult.getValidationErrors())
                .containsKey(2)
                .containsValue(singletonList("Detailed error message"));
    }

    @Test
    public void shouldCatchExceptionsWhileLoadingExternalForecastData() {
        //given
        ExcelWorkbook workbook = createFilledWorkbook();
        given(forecastMapperMock.convert(any(), any())).willReturn(createValidMultiforecast());
        willThrow(new RuntimeException("Some message")).given(externalDataReceiverMock).getForecastExternalData(any(), any());

        //when
        ImportResult importResult = forecastImportService.importForecasts(workbook, User.builder().build());

        //then
        assertThat(importResult.getValidationErrors())
                .containsKey(2)
                .containsValue(singletonList(INTERNAL_ERROR));
    }

    @Test
    public void shouldCatchExceptionsWhileValidatingMultiForecast() {
        //given
        ExcelWorkbook workbook = createFilledWorkbook();
        given(forecastMapperMock.convert(any(), any())).willReturn(createValidMultiforecast());
        willThrow(new RuntimeException("Some message")).given(externalDataValidatorMock).validate(any(), any());

        //when
        ImportResult importResult = forecastImportService.importForecasts(workbook, User.builder().build());

        //then
        assertThat(importResult.getValidationErrors())
                .containsKey(2)
                .containsValue(singletonList(INTERNAL_ERROR));
    }

    private MultiForecast createValidMultiforecast() {
        MultiForecast multiForecast = new MultiForecast();
        multiForecast.setForecasts(singletonList(new WeeklyQuantity(201701, 1)));
        AllocationPreference allocationPreference = new AllocationPreference();
        allocationPreference.setRateType(RateType.FAK);
        multiForecast.setDetails(new ForecastDetails(1, "name", new Seaport(1), new Seaport(2), "22P1", "22P1 description", "commetns...", singletonList(allocationPreference)));
        return multiForecast;
    }

    private ExcelWorkbook createFilledWorkbook() {
        ExcelWorkbook workbook = new ExcelWorkbook();
        ExcelWorksheet worksheet = new ExcelWorksheet();
        ArrayList<List<Cell>> cells = new ArrayList<>();
        cells.add(toCells(asList("Customer Name", "Customer Alias", "PoL", "PoD",
                "Allocation Preference #1 Rate Type", "Allocation Preference #1 Carrier", "Allocation Preference #1 Contract", "Allocation Preference #1 Preferred Service",
                "Allocation Preference #2 Rate Type", "Allocation Preference #2 Carrier", "Allocation Preference #2 Contract", "Allocation Preference #2 Preferred Service",
                "Allocation Preference #3 Rate Type", "Allocation Preference #3 Carrier", "Allocation Preference #3 Contract", "Allocation Preference #3 Preferred Service",
                "Comments", "Container Type", "WK 43, 2017")));
        cells.add(toCells(asList("", "alias", "FAK", "", "", "", "", "", "", "", "", "", "", "", "", "", "comments...", "22P1", "1")));
        worksheet.setCells(cells);
        workbook.setWorksheets(singletonList(worksheet));
        return workbook;
    }

    private List<List<Cell>> createFilledRows(int numberOfRows) {
        List<List<Cell>> rows = new ArrayList<>();
        for (int i = 0; i < numberOfRows; i++) {
            rows.add(toCells(singletonList("random value")));
        }

        return rows;
    }

    private List<Cell> toCells(List<String> values) {
        return values.stream().map(Cell::new).collect(Collectors.toList());
    }
}