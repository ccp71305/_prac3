package com.inttra.mercury.selfservicereportsengine.email.model;

import com.inttra.mercury.selfservicereportsengine.email.enums.EmailType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class EmailParams {

    private EmailType emailType;

    private String preferredLanguage;

    private String userId;

    private String creatorName;

    private List<String> emailAddress;




}
