package com.inttra.mercury.cam.excel;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExcelWorksheet {
    @NotEmpty
    private String sheetName;

    private List<List<Cell>> cells;
}
