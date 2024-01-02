package com.inttra.mercury.manage.geography.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GeographyManagementConfig {

    @NotEmpty
    @Valid
    private String bucketName;
}
