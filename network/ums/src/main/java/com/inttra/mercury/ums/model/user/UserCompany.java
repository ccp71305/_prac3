package com.inttra.mercury.ums.model.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import jakarta.validation.Valid;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@EqualsAndHashCode
public class UserCompany {
    @Valid
    @NonNull
    private String inttraCompanyId;

    @Valid
    @NonNull
    private boolean preferred;
}
