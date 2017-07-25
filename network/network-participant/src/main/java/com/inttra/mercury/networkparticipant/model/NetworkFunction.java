package com.inttra.mercury.networkparticipant.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Size;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties({"networkParticipantId"})
public class NetworkFunction {

    private int id;

    private Integer networkParticipantId;

    // Carrier_VO, Shipper, Forwarder, Carrier_NVO, NotifyParty, Consignee, Requestor, Agent, UltimateConsignee, OriginalShipper, Supplier, Manufacturer, CustomsBroker
    private NetworkFunctionCodeType functionCode;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDateUtc;

    @Size(max = 35)
    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDateUtc;

    @Size(max = 35)
    private String lastModifiedBy;

}
