package com.inttra.mercury.excel.impl;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class ExcelRow {

    List<ExcelCell> cells;

    public void addCell(String cellReference, String value) {
        if(cells == null) {
            this.cells = new ArrayList<>();
        }
        cells.add(ExcelCell.builder().cellReference(cellReference).value(value).build());
    }
}
