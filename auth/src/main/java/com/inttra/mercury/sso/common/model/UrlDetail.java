package com.inttra.mercury.sso.common.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UrlDetail {
    private String component;
    private String baseUrl;
    private String appName;
    private boolean appNameRequired;
    private String function;
    private boolean functionRequired;
    private boolean appendSlashAtEnd;
}
