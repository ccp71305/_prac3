package com.inttra.mercury.oceanschedules.process.common.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Data
public class ServiceEnablement {

    private long id;
    private String externalServiceName;
    private String application;
    private boolean enabledFlag;
    private String description;
    private Integer tokenCount;
    private Integer tokenInterval;
    private String tokenIntervalUnit;
    private String createdBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdDate;
    private String lastModifiedBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastModifiedDate;

}
