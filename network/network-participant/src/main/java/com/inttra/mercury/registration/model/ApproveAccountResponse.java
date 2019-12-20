
package com.inttra.mercury.registration.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@JacksonXmlRootElement(localName = "approveAccountResponse", namespace = "http://xml.inttra.com/registration/services/01")
public class ApproveAccountResponse {
    @JsonProperty(value = "RegistrationResponse", required = true)
    private RegistrationResponseType registrationResponse;
}
