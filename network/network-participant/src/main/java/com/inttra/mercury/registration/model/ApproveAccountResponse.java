
package com.inttra.mercury.registration.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.XmlType;


@Data
@NoArgsConstructor
@XmlType(name = "",namespace = "http://xml.inttra.com/registration/services/01")
public class ApproveAccountResponse {
    @JsonProperty(value = "RegistrationResponse", required = true)
    private RegistrationResponseType registrationResponse;
}
