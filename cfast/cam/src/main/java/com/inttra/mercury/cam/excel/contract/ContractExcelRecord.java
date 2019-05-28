package com.inttra.mercury.cam.excel.contract;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ContractExcelRecord {
    static class Column {
        final static int CARRIER_SCAC = 0;
        final static int CONTRACT_ID = 1;
        final static int EFFECTIVE_FROM = 2;
        final static int EFFECTIVE_UNTIL = 3;
        final static int COMMENT = 4;
        final static int CONTRACT_MQC = 5;
        final static int TRADELANE = 6;
    }

    private String carrierScac;
    private String contractId;
    private LocalDate effectiveFrom;
    private LocalDate effectiveUntil;
    private String comment;
    private Integer contractMqc;
    private String tradeLane;
    private List<CommitmentExcelRecord> commitments;
}
