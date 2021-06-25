package com.inttra.mercury.rewards.persistence.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RewardEnrollment {
    private String companyId;
    private RewardType recordType;
    private GTATrainingEnrollment gtaTrainingEnrollment;
}
