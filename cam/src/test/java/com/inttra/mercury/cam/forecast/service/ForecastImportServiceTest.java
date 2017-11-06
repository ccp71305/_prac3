package com.inttra.mercury.cam.forecast.service;

import com.inttra.mercury.cam.excel.Cell;
import com.inttra.mercury.cam.excel.ExcelWorkbook;
import com.inttra.mercury.cam.excel.ExcelWorksheet;
import com.inttra.mercury.cam.excel.forecast.ExcelRowsThresholdExceeded;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;


@RunWith(MockitoJUnitRunner.class)
public class ForecastImportServiceTest {

    @InjectMocks
    private ForecastImportService forecastImportService;

    @Test
    public void shouldNotAllowToImportMoreThanThousandRows() {
        //given
        ExcelWorkbook workbook = new ExcelWorkbook();
        ExcelWorksheet worksheet = new ExcelWorksheet();
        List<List<Cell>> rows = createFilledRows(1001);
        worksheet.setCells(rows);
        workbook.setWorksheets(Collections.singletonList(worksheet));

        //when
        Throwable throwable = Assertions.catchThrowable(() -> forecastImportService.importForecasts(workbook, null));

        //then
        assertThat(throwable)
                .isInstanceOf(ExcelRowsThresholdExceeded.class)
                .hasMessageContaining("allowed 1000, but was 1001");
    }

    private List<List<Cell>> createFilledRows(int numberOfRows) {
        List<List<Cell>> rows = new ArrayList<>();
        for (int i = 0; i < numberOfRows; i++) {
            Cell cell = new Cell();
            cell.setV("random value");
            rows.add(Collections.singletonList(cell));
        }

        return rows;
    }
}