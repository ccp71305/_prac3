package com.inttra.mercury.users.providers.ptui.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.auth.model.Address;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PTUIUserDetails {

    private int userId;

    private int newUserId;

    private Boolean migrated;

    private String pwStatus;

    private String loginName;

    private String userAccountStatus;

    private String password;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date expirationDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date creationDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastAccess;

    private int loginFailure;

    private String firstFailure;

    private int lastLegalAgreementId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastLegalAgreementDate;

    private String firstName;

    private String surname;

    private String middleName;

    private String companyName;

    private String emailAddress;

    private String primaryPhone;

    private String mobilePhone;

    private String fax;

    private String position;

    private String department;

    private String preferredLanguage;

    private String inttraCompanyId;

    private Integer globalId;

    private Integer networkParticipantId;

    private Address address;

    private String userOfacStatus;

    private boolean admin;

    private boolean forceMigration;
}
