package com.inttra.mercury.cam.excel;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExcelWorkbook {
    @NotEmpty
    private String uniqueId;
    @NotEmpty
    private List<ExcelWorksheet> worksheets;
}