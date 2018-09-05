package com.inttra.mercury.cam.excel;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExcelWorkbook {
    @NotNull
    private List<ExcelProperty> properties;

    @NotEmpty
    private String uniqueId;

    @NotEmpty
    private List<ExcelWorksheet> worksheets;
}