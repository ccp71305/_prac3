package com.inttra.mercury.aw.uploads.infrastructure.uploadtype;

import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;

import java.util.List;

@Data
public class UploadTypeConfig {
    @NotBlank
    private String application;
    @NotBlank
    private String type;
    private List<String> allowedRoles;
    private String archiveFormatType;
    private String mftId;
}
