package com.inttra.mercury.sso.common.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import java.util.Date;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UrlDetail {
    private Integer id;

    @NotNull
    private String component;
    private String baseUrl;
    private String appName;
    private boolean appNameRequired;
    private String function;
    private boolean functionRequired;
    private boolean appendSlashAtEnd;
    private boolean active;

    // Audit
    private Date createdDate;
    private String createdBy;
    private Date lastModifiedDate;
    private String lastModifiedBy;
}
