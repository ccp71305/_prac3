package com.inttra.mercury.cam.excel.contract;

import com.inttra.mercury.cam.core.model.RateType;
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
public class ContractExcelRow {
    static class Column {
        final static int CARRIER_SCAC = 0;
        final static int CONTRACT_ID = 1;
        final static int EFFECTIVE_FROM = 2;
        final static int EFFECTIVE_UNTIL = 3;
        final static int COMMENT = 4;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Commitment {
        final static int RATE_TYPE = 0;
        final static int MQC = 1;
        final static int ACCOUNT_ALIAS = 2;

        private RateType rateType;
        private int mqc;
        private String accountAlias;
    }

    private String carrierScac;
    private String contractId;
    private LocalDate effectiveFrom;
    private LocalDate effectiveUntil;
    private String comment;
    private List<Commitment> commitments;
}
