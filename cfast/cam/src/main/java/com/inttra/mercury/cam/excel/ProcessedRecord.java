package com.inttra.mercury.cam.excel;

import com.inttra.atlantida.helper.ErrorString;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProcessedRecord<T> {

    private Integer rowIndex;

    private T bean;

    private List<ErrorString> errors;

    public boolean isValid() {
        return errors.isEmpty();
    }
}