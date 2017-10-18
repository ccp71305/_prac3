package com.inttra.mercury.cam.excel;

import lombok.Data;

import java.util.List;

import static org.apache.commons.lang3.StringUtils.isNotBlank;

@Data
public class ExcelRow {

    private final List<Cell> cells;

    public static ExcelRow fromCells(List<Cell> cells) {
        return new ExcelRow(cells);
    }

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

}
