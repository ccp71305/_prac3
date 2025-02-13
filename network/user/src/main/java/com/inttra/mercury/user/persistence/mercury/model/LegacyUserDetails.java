package com.inttra.mercury.user.persistence.mercury.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.auth.model.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

import static com.inttra.mercury.user.persistence.mercury.UserConstant.INTTRA_IDPPROVIDER;

@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LegacyUserDetails {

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

    private Integer networkParticipantId;

    private Address address;

    private String userOfacStatus;

    private boolean admin;

    private boolean forceMigration;


    private Integer globalId;

    public User buildInttraUser() {
        return User.builder()
                .userId(getUserId())
                .legacyUserId(getUserId())
                .companyId(Integer.parseInt(getInttraCompanyId()))
                .loginName(getLoginName())
                .networkParticipantId(getNetworkParticipantId())
                .companyName(getCompanyName())
                .primaryPhone(getPrimaryPhone())
                .mobilePhone(getMobilePhone())
                .fax(getFax())
                .emailAddress(getEmailAddress())
                .firstName(getFirstName())
                .middleName(getMiddleName())
                .surName(getSurname())
                .position(getPosition())
                .department(getDepartment())
                .preferredLanguage(getPreferredLanguage())
                .lastLegalAgreementId(getLastLegalAgreementId())
                .lastLegalAgreementDate(getLastLegalAgreementDate())
                .lastLogin(getLastAccess())
                .userStatus(LegacyUserAccountStatusType.fromStatus(getUserAccountStatus()) != null ? LegacyUserAccountStatusType.fromStatus(getUserAccountStatus()).getCloudStatus() : null)
                .address(getAddress())
                .migrated(getMigrated())
                .userOfacStatus(getUserOfacStatus())
                .legacyAdmin(isAdmin())
                .forceSecurityUpgrade(isForceMigration())
                .globalId(getGlobalId())
                .idpProvider(INTTRA_IDPPROVIDER)
                .legacyUser(true)
                .build();
    }
}
