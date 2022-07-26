package com.inttra.mercury.selfservicereportsengine.engine.output.excel;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class ResultSheet {

    private String name;

    private int rowsOffSet;

    private List<Object> results;

    private Class<?> headerClass;
}
