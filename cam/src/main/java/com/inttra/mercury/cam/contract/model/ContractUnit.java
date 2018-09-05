package com.inttra.mercury.cam.contract.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ContractUnit {
    private String uniqueId;
    private Integer carrierParticipantId;
    private String contractNumber;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveFrom;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveUntil;

    public static ContractUnit from(Contract contract) {
        return ContractUnit.builder()
                .uniqueId(contract.getUniqueId())
                .carrierParticipantId(contract.getCarrierParticipantId())
                .contractNumber(contract.getContractNumber())
                .effectiveFrom(contract.getEffectiveFrom())
                .effectiveUntil(contract.getEffectiveUntil())
                .build();
    }
}
