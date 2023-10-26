package com.inttra.mercury.providers.ebl.wavebl.registration.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.providers.common.model.ProviderResponse;
import com.inttra.mercury.providers.ebl.wavebl.common.model.WaveBLErrorTranslation;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.WaveBLResponse;
import com.inttra.mercury.util.ResourceHelper;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static com.inttra.mercury.providers.common.utils.Constants.WAVE_BL_REGISTER_RESPONSE;
import static com.inttra.mercury.providers.ebl.wavebl.common.Constants.WAVE_BL_ERROR_TRANSLATION_RESOURCE;
import static com.inttra.mercury.providers.ebl.wavebl.common.Constants.prepErrorMessage;

/**
 * This class represents the INTTRA canonical class for WaveBLResponse
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder(builderMethodName = "newBuilder")
@Slf4j
public class WaveBLInttraResponse extends ProviderResponse {

    private static final String ERROR_CODE_KEY = "errorCode";

    private WaveBLResponse waveBLResponse;

    private String responseId;

    private String errorText;

    @Override
    public String getMessageIdentifier() {
        return WAVE_BL_REGISTER_RESPONSE;
    }

    @Override
    public Map<String, String> responseDetails() {
        Map<String, String> responseDetails = new HashMap<>();
        if(this.waveBLResponse != null) {
            responseDetails.put(ERROR_CODE_KEY, String.valueOf(Optional.ofNullable(waveBLResponse).map(WaveBLResponse::getErrorCode).orElse(0)));
        }
        return responseDetails;
    }

    @JsonIgnore
    public static WaveBLInttraResponseBuilder newBuilder(WaveBLResponse waveBLResponse) {
        if(waveBLResponse != null) {
            final int messageErrorCode = Optional.ofNullable(waveBLResponse).map(WaveBLResponse::getErrorCode).orElse(0);
            String customErrorMessage = null;
            if(messageErrorCode != 0) {  // error  == 0 is success
                final String errorMessage = Optional.ofNullable(waveBLResponse).map(WaveBLResponse::getErrorMessage)
                        .map(str -> prepErrorMessage(str)).orElse("");
                try {
                    List<WaveBLErrorTranslation> errorTranslations = ResourceHelper.getJsonResource(WAVE_BL_ERROR_TRANSLATION_RESOURCE, new TypeReference<List<WaveBLErrorTranslation>>() {});
                    customErrorMessage = errorTranslations.stream()
                            .filter(Objects::nonNull)
                            .filter(eTranslation -> messageErrorCode == eTranslation.getErrorCode())
                            .filter(eTranslation -> eTranslation.getErrorMessage().equalsIgnoreCase(errorMessage))
                            .map(WaveBLErrorTranslation::getCustomErrorMessage)
                            .findFirst().orElse(errorMessage);

                } catch (IOException e) {
                    // do nothing
                    customErrorMessage = errorMessage;
                    log.error("Error during error translations - ", e);
                }
                return new WaveBLInttraResponseBuilder().errorText(customErrorMessage).waveBLResponse(waveBLResponse);
            }
            return new WaveBLInttraResponseBuilder().waveBLResponse(waveBLResponse);
        }
        return new WaveBLInttraResponseBuilder();
    }
}
