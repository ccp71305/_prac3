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
public class BusinessPartnerDetail {

    private Long businessPartnerDetailId;
    private Long businessPartnerId;
    private Integer notifyCarrierResponse;
    private String customerComments;
    private Integer partnerRequestStatusReasonId;
    private Integer createdById;
    private Date createdDate;
    private Integer modifiedById;
    private Date modifiedDate;
    private Integer active;
}
