package com.inttra.mercury.cam.excel;

import com.inttra.atlantida.helper.ErrorString;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class ProcessedRecord<T> {

    private final Integer rowIndex;

    private final T bean;

    private final List<ErrorString> errors;

    public boolean isValid() {
        return errors.isEmpty();
    }
}