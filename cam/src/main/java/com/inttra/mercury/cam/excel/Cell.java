package com.inttra.mercury.cam.excel;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * https://github.com/SheetJS/js-xlsx
 * Represents a cell in the library.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Cell {
    public static final String STRING_ID = "s";
    public static final String NUMBER_ID = "n";

    /**
     * Raw value.
     */
    private String v;

    /**
     * Formatted value.
     */
    private String w;

    /**
     * Cell type.
     */
    private String t = STRING_ID;

    public Cell(String value) {
        this.v = value;
        this.w = value;
        this.t = STRING_ID;
    }

    public static Cell empty() {
        return new Cell(null, null, STRING_ID);
    }

    public boolean isNumber() {
        return t != null && t.equals(NUMBER_ID);
    }
}
