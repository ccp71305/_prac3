package com.inttra.mercury.connections.persistence.model.inttra;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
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
public class PartnershipRequestConnectionDetail {

    private Long partnerShipRequestConnectionDetailId;
    private Integer customerCompanyId;
    private Integer carrierCompanyId;
    private Long partnerRequestAttributeTypeId;
    private String partnerRequestAttributeValue;
    private Integer createdById;
    private Date createdDate;
    private Integer modifiedById;
    private Date modifiedDate;

    public static PartnershipRequestConnectionDetail builderFromConnRequest(InttraPrincipal inttraPrincipal, CarrierConnectionRequest carrierConnectionRequest, PartnershipRequestAttributeType attributeType) {
        return PartnershipRequestConnectionDetail.builder()
                .customerCompanyId(carrierConnectionRequest.getCustomerINTTRACompanyId())
                .carrierCompanyId(carrierConnectionRequest.getCarrierINTTRACompanyId())
                .partnerRequestAttributeTypeId(Long.valueOf(attributeType.getCode()))
                .partnerRequestAttributeValue(carrierConnectionRequest.getNamedDataFieldValue(attributeType.getDataFieldName()))
                .createdById(inttraPrincipal.getLegacyId())
                .modifiedById(inttraPrincipal.getLegacyId())
                .build();
    }
}
