package com.inttra.mercury.aw.uploads.application.status;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.NotNull;

@Data
@NoArgsConstructor
public final class InitTrackingBody {
    @NotBlank
    private String fileName;
    @NotNull
    private Integer inttraCompanyId;
    private String userLoginName;
    private String userName;
    private String userSurname;
}