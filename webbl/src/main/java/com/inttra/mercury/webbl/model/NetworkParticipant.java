package com.inttra.mercury.webbl.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.util.CommonConstants;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class NetworkParticipant {

    private int id;

    @Size(max = 35)
    private String globalId;

    @Size(min = 1, max = 80, message = "Company name size must be between 1 and 80")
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

    private Contact contact;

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
    public boolean isINTTRA() {
        return CommonConstants.INTTRA_COMPANY_ID_INTEGER.equals(this.inttraCompanyId);
    }

    @JsonIgnore
    public String getCustomerPrimaryCountry() {
        if (this.address != null && !this.address.isEmpty()) {
            return this.address.get(0).getCountry();
        }
        return null;
    }

    @JsonIgnore
    public Address getPrimaryAddress() {
        if (this.address != null && !this.address.isEmpty()) {
            return this.address.get(0);
        }
        return null;
    }
}
