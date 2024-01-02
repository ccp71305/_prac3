package com.inttra.mercury.networkparticipant.model.company;

import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.NotEmpty;

@Getter
@Setter
public class CompanyCreationConfig {

    @NotEmpty
    private String approverUserId;
}
