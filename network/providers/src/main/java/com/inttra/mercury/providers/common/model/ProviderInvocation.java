package com.inttra.mercury.providers.common.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProviderInvocation {

    @Positive
    private int id;

    @NotNull
    private ProviderType providerType;

    @NotEmpty
    private String providerId;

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

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private ProviderResponse response;

    private String responseId;

    private boolean active;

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
}
