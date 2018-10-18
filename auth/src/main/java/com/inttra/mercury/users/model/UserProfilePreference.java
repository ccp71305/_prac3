package com.inttra.mercury.users.model;


import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Builder;
import lombok.Data;

import java.util.Date;

@Data
@Builder
public class UserProfilePreference {

    private Integer userId;
    private boolean userInfoPreference;
    private boolean companyInfoPreference;
    private boolean inttraEntitlementPreference;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDate;

    public UserProfilePreference(){

    }


    public UserProfilePreference(int argUSerId, boolean argUserInfoPreference,
                                 boolean argCompanyInfoPreference, boolean argInttraEntitlementPreference,
                                 Date argCreatedDate, Date argLastModifiedDate){
        this.userId = argUSerId;
        this.userInfoPreference = argUserInfoPreference;
        this.companyInfoPreference = argCompanyInfoPreference;
        this.inttraEntitlementPreference = argInttraEntitlementPreference;
        this.createdDate = argCreatedDate;
        this.lastModifiedDate = argLastModifiedDate;
    }

}
