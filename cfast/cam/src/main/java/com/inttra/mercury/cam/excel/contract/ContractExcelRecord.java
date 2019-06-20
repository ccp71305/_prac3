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
    private String carrierScac;
    private String contractId;
    private LocalDate effectiveFrom;
    private LocalDate effectiveUntil;
    private String contractVersionNumber;
    private String comment;
    private Integer contractMqc;
    private String tradeLane;
    private List<CommitmentExcelRecord> commitments;
}
