package com.inttra.mercury.providers.common.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.base.Strings;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProviderInvocation {

    private int id;

    @NotNull
    private ProviderType providerType;

    @NotNull
    private ProviderIdentifierType providerId;

    @Positive
    private int providerNetworkParticipantId;

    @Positive
    private int requestorNetworkParticipantId;

    @NotNull
    private RequestType requestType;

    private String requestId;

    @NotNull
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private ProviderRequest request;

    @NotNull
    private String status;

    @JsonProperty(value = "statusDisplayValue", access = JsonProperty.Access.READ_ONLY)
    private String statusDisplayValue;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private ProviderResponse response;

    private String responseId;

    private boolean active;

    // These attributes must be custom populated by every time and will not be persisted in DB.
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Map<String, String> dynamicAttributes;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDate;

    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDate;

    private String lastModifiedBy;

    @JsonProperty(value = "errorText", access = JsonProperty.Access.READ_ONLY)
    public String getErrorText() {
        if(response != null) {
            return response.getErrorText();
        }
        return null;
    }

    @JsonProperty(value = "responseId", access = JsonProperty.Access.READ_ONLY)
    public String getResponseId() {
        if(!Strings.isNullOrEmpty(this.responseId)) {
            return this.responseId;
        }

        if(response != null) {
            this.responseId = this.response.getResponseId();
        }
        return this.responseId;
    }

    public Map<String, String> getDynamicAttributes() {
        if(dynamicAttributes == null) {
            dynamicAttributes = new HashMap<>();
        }

        if(response != null && response.responseDetails() != null) {
            response.responseDetails().entrySet().forEach(det -> dynamicAttributes.put(det.getKey(), det.getValue()));
        }
        return dynamicAttributes;
    }
}
