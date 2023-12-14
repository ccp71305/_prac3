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
public class UmsUser {

    @NonNull
    @Valid
    private String firstName;

    @NonNull
    @Valid
    private String lastName;

    @NonNull
    @Valid
    private String email;

    private String preferredLocale = "en";

    @NonNull
    @Valid
    private String preferredTimezone;

    @NonNull
    @Valid
    private Integer preferredPagination;
}
