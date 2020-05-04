
package com.inttra.mercury.registration.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationResponseType {

    @JsonProperty(value = "ResponseHeader", required = true)
    private ResponseHeaderType responseHeader;
    @JsonProperty(value = "ResponsePayload", required = true)
    private ResponsePayload responsePayload;

}
