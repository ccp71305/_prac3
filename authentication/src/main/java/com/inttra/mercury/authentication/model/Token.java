package com.inttra.mercury.authentication.model;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

/**
 *
 */
public class Token {

    private String accessToken;

    private String clientId;

    private int userId;

    private String grantType;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date tokenGeneratedUtc;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date tokenLastAccessUtc;

}
