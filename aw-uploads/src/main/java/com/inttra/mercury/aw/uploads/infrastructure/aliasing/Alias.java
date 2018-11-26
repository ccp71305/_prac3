package com.inttra.mercury.aw.uploads.infrastructure.aliasing;

import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;
import org.hibernate.validator.constraints.NotEmpty;

import java.util.List;

@Data
public class Alias {
    @NotBlank
    private String application;
    @NotBlank
    private String type;
    @NotEmpty
    private List<String> requiredRoles;
    @NotBlank
    private String archiveFormatType;
    @NotBlank
    private String mftId;
}
