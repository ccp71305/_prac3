package com.inttra.mercury.manage.geography.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GeographyManagementConfig {

    @NotEmpty
    @Valid
    private String bucketName;
}
