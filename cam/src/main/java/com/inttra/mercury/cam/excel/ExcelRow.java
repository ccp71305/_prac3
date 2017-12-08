package com.inttra.mercury.cam.excel;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

import static org.apache.commons.lang3.StringUtils.isNotBlank;

@Data
public class ExcelRow {
    private final int rowIndex;
    private final List<Cell> cells;

    public boolean isEmpty() {
        return cells == null || cells.isEmpty() ||
                cells.stream().noneMatch(cell -> cell != null && isNotBlank(cell.getV()));
    }

    public String getColumnValue(int columnIndex) {
        return cells.get(columnIndex) == null ? null : cells.get(columnIndex).getV();
    }

    public String getColumnValue(int columnIndex, String defaultStr) {
        return cells.get(columnIndex) == null ? defaultStr : cells.get(columnIndex).getV();
    }

    public static ExcelRow fromCells(int rowIndex, List<Cell> cells) {
        return new ExcelRow(rowIndex, cells);
    }

    public static List<ExcelRow> fromWorksheet(ExcelWorksheet excelWorksheet) {
        List<ExcelRow> rows = new ArrayList<>();
        List<List<Cell>> cellsList = excelWorksheet.getCells();

        for (int i = 0; i < cellsList.size(); i++) {
            List<Cell> cells = cellsList.get(i);
            ExcelRow row = ExcelRow.fromCells(i + 1, cells);
            if (!row.isEmpty()) {
                rows.add(row);
            }
        }
        return rows;
    }
}
