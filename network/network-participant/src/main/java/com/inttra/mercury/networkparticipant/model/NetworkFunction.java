package com.inttra.mercury.networkparticipant.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Size;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(value = {"networkParticipantId", "active"}, ignoreUnknown = true)
public class NetworkFunction {

    private Integer networkParticipantId;

    // Carrier_VO, Shipper, Forwarder, Carrier_NVO, NotifyParty, Consignee, Requestor, Agent, UltimateConsignee, OriginalShipper, Supplier, Manufacturer, CustomsBroker
    private NetworkFunctionCodeType functionCode;

    private boolean active;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDateUtc;

    @Size(max = 35)
    private String lastModifiedBy;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public String getDisplayValue() {
        return this.functionCode.getDisplayValue();
    }

    @Override
    public String toString() {
        return functionCode != null ? functionCode.getDisplayValue() : null;
    }
}
