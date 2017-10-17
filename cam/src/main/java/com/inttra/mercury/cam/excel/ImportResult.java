package com.inttra.mercury.cam.excel;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ImportResult {
    private String uniqueId;
    private Map<Integer, List<String>> validationErrors;
}
