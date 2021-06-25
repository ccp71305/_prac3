package com.inttra.mercury.rewards.persistence.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;

@NoArgsConstructor
@AllArgsConstructor
@Data@Builder
public class GTAEnrollmentRequest {

    @NotEmpty
    private String inttraCompanyId;

    @NotEmpty
    private String emailAddress;
}
