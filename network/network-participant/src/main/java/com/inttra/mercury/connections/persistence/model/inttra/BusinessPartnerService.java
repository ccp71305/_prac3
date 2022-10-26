package com.inttra.mercury.connections.persistence.model.inttra;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class BusinessPartnerService {

    private Long businessPartnerServiceId;

    private Long serviceSubscriptionId;

    private Long businessPartnerId;

    private Integer serviceId;

    private Integer active;

    private Integer modifiedById;

    private Date modifiedDate;
}
