package com.inttra.mercury.networkparticipant.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.util.CommonConstants;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NetworkParticipant {

    private int id;

    @Size(max = 35)
    private String globalId;

    @Size(max = 80)
    private String name;

    @Size(max = 35)
    private String name1;

    @Size(max = 35)
    private String name2;

    private boolean registered;

    private boolean headquarter;

    private Integer globalParentId;

    private List<Address> address;

    private List<Identifier<NetworkParticipantIdentifierType>> identifier;

    private List<NetworkFunction> networkFunction;

    private Contact contact;

    private List<ParticipantModule> moduleStatus;

    @Size(max = 35)
    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDateUtc;

    @Size(max = 35)
    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDateUtc;

    @Size(max = 35)
    private String lastModifiedBy;

    private Integer inttraCompanyId;

    public String getScacCode() {
        if (identifier != null) {
            return identifier.stream()
                    .filter(id -> id.getType().equals(NetworkParticipantIdentifierType.scacCode))
                    .findFirst()
                    .map(Identifier::getValue)
                    .orElse(null);
        }
        return null;
    }

    @JsonIgnore
    public boolean hasVesselOperatingCarrierRole() {
        return CollectionSupport.collectionHas(CollectionSupport.allOrEmptyList(networkFunction, NetworkFunction::getFunctionCode), NetworkFunctionCodeType.Carrier_VO);
    }

    @JsonIgnore
    public boolean hasNonVesselOperatingCarrierRole() {
        return CollectionSupport.collectionHas(CollectionSupport.allOrEmptyList(networkFunction, NetworkFunction::getFunctionCode), NetworkFunctionCodeType.Carrier_NVO);
    }

    @JsonIgnore
    public boolean hasCarrierRoles() {
        return CollectionSupport.allOrEmptyList(networkFunction, NetworkFunction::getFunctionCode).stream()
                .filter(Objects::nonNull)
                .anyMatch(functionCode ->
                        (functionCode.equals(NetworkFunctionCodeType.Carrier_NVO)
                                || functionCode.equals(NetworkFunctionCodeType.Carrier_VO)));
    }

    @JsonIgnore
    public boolean hasCustomerRoles() {
        return CollectionSupport.allOrEmptyList(networkFunction, NetworkFunction::getFunctionCode).stream()
                .filter(Objects::nonNull)
                .anyMatch(functionCode ->
                        !(functionCode.equals(NetworkFunctionCodeType.Carrier_NVO)
                                || functionCode.equals(NetworkFunctionCodeType.Carrier_VO)));
    }

    @JsonIgnore
    public boolean isINTTRA() {
        return CommonConstants.INTTRA_COMPANY_ID_INTEGER.equals(this.inttraCompanyId);
    }

    @JsonIgnore
    public String getCustomerPrimaryCountry() {
        if(this.address != null && !this.address.isEmpty()) {
            this.address.get(0).getCountry();
        }
        return null;
    }
}
