package com.inttra.mercury.selfservicereportsengine.engine.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class ReportInfo {
    private List<String> info;
    private int createAtRowIndex;
    private int createAtCellIndex;
}
