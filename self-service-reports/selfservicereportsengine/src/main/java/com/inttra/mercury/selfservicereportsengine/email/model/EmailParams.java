package com.inttra.mercury.selfservicereportsengine.email.model;

import com.inttra.mercury.selfservicereportsengine.email.enums.EmailType;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class EmailParams {

    private EmailType emailType;

    private String preferredLanguage;

    private String userId;

    private String creatorName;

    private Set<String> emailAddress;

    private byte[] attachmentContent;

    private String attachmentType;

    private RequestParameters requestParams;

    private String runDateTime;

    private Long reportId;

}
