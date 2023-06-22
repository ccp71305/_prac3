package com.inttra.mercury.providers.ebl.wavebl.registration.model;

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

/**
 * This class represents the INTTRA canonical class for WaveBLResponse
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public class WaveBLInttraResponse extends ProviderResponse {

    private WaveBLResponse waveBLResponse;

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
            int errorCode = Optional.ofNullable(waveBLResponse).map(WaveBLResponse::getErrorCode).orElse(0);
            if(errorCode != 0) {  // error  == 0 is success
                String errorMessage = Optional.ofNullable(waveBLResponse).map(WaveBLResponse::getErrorMessage).orElse("");
                String exceptionMessage = Optional.ofNullable(waveBLResponse).map(WaveBLResponse::getException).orElse("");
                StringBuilder stringBuilder = new StringBuilder(String.format("Error Code - %s", errorCode));
                if(!Strings.isNullOrEmpty(errorMessage)) {
                    stringBuilder.append(String.format(",  Error Message - %s", errorMessage));
                }

                if(!Strings.isNullOrEmpty(exceptionMessage)) {
                    stringBuilder.append(String.format(", Exception - %s", exceptionMessage));
                }
                return stringBuilder.toString();
            }
        }
        return null;
    }

    @Override
    public String getMessageIdentifier() {
        return WAVE_BL_REGISTER_RESPONSE;
    }
}
