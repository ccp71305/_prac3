package com.inttra.mercury.cam.excel;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExcelProperty {
    private String propertyName;
    private String propertyValue;
}
