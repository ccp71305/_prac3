package com.inttra.mercury.aw.uploads.infrastructure.uploadtype;

import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class UploadTypeConfig {
    @NotBlank
    private String application;
    @NotBlank
    private String type;
    @NotNull
    private List<String> requiredRoles;
    @NotBlank
    private String archiveFormatType;
    @NotBlank
    private String mftId;
}
