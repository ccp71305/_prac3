package com.inttra.mercury.cam.excel.contract;

import com.inttra.mercury.cam.core.model.RateType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CommitmentExcelRecord {
    static class Column {
        final static int RATE_TYPE = 0;
        final static int MQC = 1;
        final static int ACCOUNT_ALIASES = 2;
    }

    private RateType rateType;
    private Integer mqc;
    private List<String> accountAliases;
}
