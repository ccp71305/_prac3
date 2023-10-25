package com.inttra.mercury.rewards.persistence.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

@NoArgsConstructor
@AllArgsConstructor
@Data@Builder
public class GTAEnrollmentRequest {

    @NotEmpty
    private String inttraCompanyId;

    @NotEmpty
    @Size(max = 80)
    private String firstName;

    @NotEmpty
    @Size(max = 80)
    private String lastName;

    @NotEmpty
    private String emailAddress;
}
