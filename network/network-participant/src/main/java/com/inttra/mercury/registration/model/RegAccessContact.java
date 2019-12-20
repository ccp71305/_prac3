
package com.inttra.mercury.registration.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class RegAccessContact {

    @JsonProperty(required = true)
    private String emailAddress;
    @JsonProperty(required = true)
    private String firstName;
    @JsonProperty(required = true)
    private String lastName;
    @JsonProperty(required = true)
    private String telephoneNumber;
    @JsonProperty(required = true)
    private String iwLogin;
}
