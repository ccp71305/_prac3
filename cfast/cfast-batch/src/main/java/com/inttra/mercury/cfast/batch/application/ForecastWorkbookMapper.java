package com.inttra.mercury.cfast.batch.application;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.appianway.MetaData;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.ExcelWorkbook;
import com.inttra.mercury.cam.excel.ExcelWorksheet;
import com.inttra.mercury.cam.excel.ProcessedRecord;
import com.inttra.mercury.cam.excel.Result;
import com.inttra.mercury.cam.excel.forecast.mapper.MultiForecastMapper;
import com.inttra.mercury.cam.forecast.model.MultiForecast;

import java.util.List;
import java.util.Map;

import static com.inttra.mercury.cam.excel.ExcelRow.fromWorksheet;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;

@Singleton
public class ForecastWorkbookMapper {
    private final MultiForecastMapper multiForecastMapper;

    @Inject
    public ForecastWorkbookMapper(MultiForecastMapper multiForecastMapper) {
        this.multiForecastMapper = multiForecastMapper;
    }

    List<ProcessedRecord<MultiForecast>> map(TenantContext tenantContext, ExcelWorkbook workbook) {

        ExcelWorksheet excelWorksheet = workbook.getWorksheets().get(0);
        List<ExcelRow> excelRows = fromWorksheet(excelWorksheet);

        ExcelRow headersRow = excelRows.get(0);
        List<ExcelRow> multiForecastRows = excelRows.subList(1, excelRows.size());

        Map<Integer, Result<MultiForecast>> rows = multiForecastRows.stream()
                .collect(toMap(ExcelRow::getRowIndex, row -> multiForecastMapper.map(row, headersRow, tenantContext)));

        if (rows.values().stream().anyMatch(Result::isFailure)) {
            return rows.entrySet().stream()
                    .map(row -> new ProcessedRecord<MultiForecast>(row.getKey(), null, row.getValue().getErrors())).collect(toList());
        }

        return rows.entrySet().stream()
                .map(row -> new ProcessedRecord<>(row.getKey(), row.getValue().get(), row.getValue().getErrors())).collect(toList());
    }
}
