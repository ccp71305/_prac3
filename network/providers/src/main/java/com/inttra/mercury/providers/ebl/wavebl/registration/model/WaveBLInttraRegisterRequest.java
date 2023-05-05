package com.inttra.mercury.providers.ebl.wavebl.registration.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.providers.common.model.ProviderRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.util.List;

@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@AllArgsConstructor
@NoArgsConstructor
public class WaveBLInttraRegisterRequest extends ProviderRequest {

    @Positive
    private int requestorCompanyId;

    @NotEmpty
    private String industry;

    @NotEmpty
    private String companyName;

    private String governmentTaxId;

    @NotNull
    private Address address;

    @NotEmpty
    private String firstName;

    @NotEmpty
    private String lastName;

    @NotEmpty
    private String emailAddress;

    @NotEmpty
    private String phoneNumber;

    @NotEmpty
    private List<NetworkParticipant> associatedCarriers;

    private boolean termAndConditionsAccepted;

    @JsonIgnore
    private String requestId;

    @Override
    @JsonIgnore
    public String getRequestId() {
        return this.requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }
}
