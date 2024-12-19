package com.inttra.mercury.txtracking.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.NotEmpty;

@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
public class WorkspaceConfig extends ApplicationConfiguration {
    @JsonProperty
    @NotEmpty
    private String s3WorkSpaceBucket;
}
