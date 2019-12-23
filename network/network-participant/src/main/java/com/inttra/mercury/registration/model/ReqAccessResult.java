
package com.inttra.mercury.registration.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ReqAccessResult {

    @JsonProperty(required = true)
    private String externalReferenceId;
    private String iwLogin;
    private String iwuserID;
    private String contactID;
    private String companyINTTRAID;
    private String passwordLink;
    @JsonProperty(value = "ExceptionBlock")
    private ExceptionBlock exceptionBlock;
}
