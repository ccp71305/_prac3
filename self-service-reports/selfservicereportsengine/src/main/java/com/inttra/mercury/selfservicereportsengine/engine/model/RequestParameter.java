package com.inttra.mercury.selfservicereportsengine.engine.model;

import com.inttra.mercury.selfservicereportsengine.engine.output.excel.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class RequestParameter {

    private String name;

    private String value;

    private String displayValue;

    private String displayName;
}
