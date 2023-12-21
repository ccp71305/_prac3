package com.inttra.mercury.providers.ebl.wavebl.common.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.providers.common.model.ProviderResponse;
import com.inttra.mercury.providers.common.model.RequestType;
import com.inttra.mercury.util.ResourceHelper;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static com.inttra.mercury.providers.common.utils.Constants.WAVE_BL_INTEGRATION_RESPONSE;
import static com.inttra.mercury.providers.ebl.wavebl.common.Constants.BUSINESS_UNIT_KEY;
import static com.inttra.mercury.providers.ebl.wavebl.common.Constants.ERROR_CODE_KEY;
import static com.inttra.mercury.providers.ebl.wavebl.common.Constants.ORGANIZATION_DOMAIN_KEY;
import static com.inttra.mercury.providers.ebl.wavebl.common.Constants.REQUEST_TOKEN_KEY;
import static com.inttra.mercury.providers.ebl.wavebl.common.Constants.WAVE_BL_ERROR_TRANSLATION_RESOURCE;
import static com.inttra.mercury.providers.ebl.wavebl.common.Constants.prepErrorMessage;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder(builderMethodName = "newBuilder")
public class WaveBLInttraIntegrationResponse extends ProviderResponse {

    private IntegrationResponse response;

    private String responseId;

    private String errorText;

    @Override
    public String getMessageIdentifier() {
        return WAVE_BL_INTEGRATION_RESPONSE;
    }

    @Override
    public Map<String, String> responseDetails() {
        Map<String, String> responseDetails = new HashMap<>();
        if(this.response != null) {
            responseDetails.put(BUSINESS_UNIT_KEY, Optional.ofNullable(response).map(IntegrationResponse::getRegistration)
                    .map(IntegratedBusinessUnitDto::getBusinessUnitId).orElse(""));
            responseDetails.put(ERROR_CODE_KEY, String.valueOf(Optional.ofNullable(response).map(IntegrationResponse::getErrorCode).orElse(0)));
            responseDetails.put(REQUEST_TOKEN_KEY, Optional.ofNullable(response).map(IntegrationResponse::getRegistration)
                    .map(IntegratedBusinessUnitDto::getRequestToken).orElse(""));
            responseDetails.put(ORGANIZATION_DOMAIN_KEY, Optional.ofNullable(response).map(IntegrationResponse::getRegistration)
                    .map(IntegratedBusinessUnitDto::getOrganizationDomain).orElse(""));
        }
        return responseDetails;
    }

    @JsonIgnore
    public WaveBLInvocationStatus getStatus(RequestType requestType) {
        if(this.response.isSuccess()) {
            return RequestType.Register.equals(requestType) ? WaveBLInvocationStatus.CONNECTED : WaveBLInvocationStatus.CONNECTED;
        }
        return WaveBLInvocationStatus.ERROR;
    }

    @JsonIgnore
    public static WaveBLInttraIntegrationResponseBuilder newBuilder(IntegrationResponse response) {
        if(response != null) {
            String responseId = Optional.ofNullable(response).map(IntegrationResponse::getRegistration)
                    .map(IntegratedBusinessUnitDto::getBusinessUnitId).orElse("");
            int messageErrorCode = Optional.ofNullable(response).map(IntegrationResponse::getErrorCode).orElse(0);
            if(messageErrorCode != 0) {
                String customErrorMessage = null;
                String errorMessage = Optional.ofNullable(response).map(IntegrationResponse::getErrorMessage)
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
                    customErrorMessage = errorMessage;
                }
                return new WaveBLInttraIntegrationResponseBuilder().responseId(responseId).errorText(customErrorMessage).response(response);
            }
            return new WaveBLInttraIntegrationResponseBuilder().responseId(responseId).response(response);
        }
        return new WaveBLInttraIntegrationResponseBuilder();
    }
}
