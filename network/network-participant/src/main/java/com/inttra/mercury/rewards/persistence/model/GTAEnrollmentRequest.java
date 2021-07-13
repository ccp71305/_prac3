package com.inttra.mercury.rewards.persistence.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;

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
