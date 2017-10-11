package com.inttra.mercury.auth.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.util.Date;

@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
@Data
@Builder
public class UserRole {

    int userid;
    String role;
    Date effectiveStartDateUtc;
    Date effectiveEndDateUtc;
    Date lastModifiedBy;
    Date lastModifiedDateUtc;


}
