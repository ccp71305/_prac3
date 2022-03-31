package com.inttra.mercury.alias.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InttraParticipantAliasEntity {

    private BigDecimal aliasEntityId;
    private BigDecimal aliasTypeId ;
    private BigDecimal ownerEntityId;
    private BigDecimal ownerEntityTypeId;
    private BigDecimal entityId;
    private BigDecimal preferredAliasId;
    private BigDecimal deleted;
    private Date createdDate;
    private BigDecimal createdByUserId;
    private Date modifiedDate;
    private BigDecimal modifiedByUserId;

}
