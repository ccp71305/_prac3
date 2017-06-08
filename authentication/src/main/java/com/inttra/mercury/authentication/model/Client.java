package com.inttra.mercury.authentication.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 *
 */
@Data
public class Client {

    private String clientName;

    private String clientId;

    private String clientSecret;

    private String clientType;

    private String tokenExpiryType;

    private String tokenTTL;

    private String status;

    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDateUtc;

    private String lastModifiedBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedByDateUtc;

}
