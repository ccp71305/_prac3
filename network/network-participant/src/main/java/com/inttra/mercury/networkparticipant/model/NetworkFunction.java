package com.inttra.mercury.networkparticipant.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties({"networkParticipantId", "active"})
public class NetworkFunction {

    private Integer networkParticipantId;

    // Carrier_VO, Shipper, Forwarder, Carrier_NVO, NotifyParty, Consignee, Requestor, Agent, UltimateConsignee, OriginalShipper, Supplier, Manufacturer, CustomsBroker
    private NetworkFunctionCodeType functionCode;
    private String networkFunctionDisplayValue;

    private boolean active;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDateUtc;

    @Size(max = 35)
    private String lastModifiedBy;

    @DynamoDBIgnore
    public String getNetworkFunctionDisplayValue() {
        return this.functionCode.getDisplayValue();

    }
}
