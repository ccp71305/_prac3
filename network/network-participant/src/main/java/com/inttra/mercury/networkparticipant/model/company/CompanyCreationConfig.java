package com.inttra.mercury.networkparticipant.model.company;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotEmpty;

@Getter
@Setter
public class CompanyCreationConfig {

    @NotEmpty
    private String approverUserId;
}
