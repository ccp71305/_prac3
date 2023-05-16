package com.inttra.mercury.providers.ebl.wavebl.registration.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.common.base.Strings;
import com.inttra.mercury.providers.common.model.ProviderResponse;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.WaveBLRegistrationFormRequestDto;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.WaveBLResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Optional;

import static com.inttra.mercury.providers.common.utils.Constants.WAVE_BL_REGISTER_RESPONSE;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public class WaveBLInttraResponse extends ProviderResponse {

    private WaveBLResponse waveBLResponse;

    @JsonIgnore
    public int getErrorCode() {
        return Optional.ofNullable(waveBLResponse).map(WaveBLResponse::getErrorCode).orElse(0);
    }

    @JsonIgnore
    public String getErrorMessage() {
        return Optional.ofNullable(waveBLResponse).map(WaveBLResponse::getErrorMessage).orElse("");
    }

    @JsonIgnore
    public String getException() {
        return Optional.ofNullable(waveBLResponse).map(WaveBLResponse::getException).orElse("");
    }

    @Override
    public String getResponseId() {
        return Optional.ofNullable(waveBLResponse)
                .map(WaveBLResponse::getResult)
                .map(WaveBLRegistrationFormRequestDto::getRequestToken)
                .orElse(null);
    }

    @Override
    public String getErrorText() {
        if(waveBLResponse != null) {
            return String.format("Error Code - %s,  Error Message - %s, Exception - %s", this.getErrorCode(), Strings.nullToEmpty(this.getErrorMessage()), Strings.nullToEmpty(this.getException()));
        }
        return null;
    }

    @Override
    @JsonIgnore
    public String getMessageIdentifier() {
        if(Strings.isNullOrEmpty(super.getMessageIdentifier())) {
            this.setMessageIdentifier(WAVE_BL_REGISTER_RESPONSE);
        }
        return this.getMessageIdentifier();
    }
}
