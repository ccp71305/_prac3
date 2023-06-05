package com.inttra.mercury.providers.ebl.wavebl.common.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.common.base.Strings;
import com.inttra.mercury.providers.common.model.ProviderResponse;
import com.inttra.mercury.providers.common.model.RequestType;
import com.inttra.mercury.providers.ebl.wavebl.registration.model.WaveBLInvocationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Optional;

import static com.inttra.mercury.providers.common.utils.Constants.WAVE_BL_INTEGRATION_RESPONSE;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public class WaveBLInttraIntegrationResponse extends ProviderResponse {

    private IntegrationResponse response;

    @Override
    public String getMessageIdentifier() {
        return WAVE_BL_INTEGRATION_RESPONSE;
    }

    @Override
    public String getResponseId() {
        // response.getErrorCode == 0 is Success
        if(response != null && response.getErrorCode() == 0 && response.getRegistration() != null) {
            return response.getRegistration().getBusinessUnitId();
        }
        return null;
    }

    @Override
    public String getErrorText() {
        int errorCode = Optional.ofNullable(response).map(IntegrationResponse::getErrorCode).orElse(0);
        if(errorCode != 0) {
            String errorMessage = Optional.ofNullable(response).map(IntegrationResponse::getErrorMessage).orElse("");
            return Strings.isNullOrEmpty(errorMessage) ? String.format("ErrorCode - %s", errorCode) :
            String.format("ErrorCode - %s, ErrorMessage - %s", errorCode, errorMessage);
        }
        return null;
    }

    @JsonIgnore
    public WaveBLInvocationStatus getStatus(RequestType requestType) {
        if(this.response.isSuccess()) {
            return RequestType.Register.equals(requestType) ? WaveBLInvocationStatus.APPROVED : WaveBLInvocationStatus.CONNECTED;
        }
        return WaveBLInvocationStatus.FAILED;
    }
}
