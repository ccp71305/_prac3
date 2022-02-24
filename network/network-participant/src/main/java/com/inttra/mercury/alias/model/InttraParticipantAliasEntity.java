package com.inttra.mercury.alias.model;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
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

    public InttraParticipantAliasEntity(BigDecimal aliasEntityId, BigDecimal aliasTypeId, BigDecimal ownerEntityId, BigDecimal ownerEntityTypeId, BigDecimal entityId, BigDecimal preferredAliasId, BigDecimal deleted, Date createdDate, BigDecimal createdByUserId, Date modifiedDate, BigDecimal modifiedByUserId) {
        this.aliasEntityId = aliasEntityId;
        this.aliasTypeId = aliasTypeId;
        this.ownerEntityId = ownerEntityId;
        this.ownerEntityTypeId = ownerEntityTypeId;
        this.entityId = entityId;
        this.preferredAliasId = preferredAliasId;
        this.deleted = deleted;
        this.createdDate = createdDate;
        this.createdByUserId = createdByUserId;
        this.modifiedDate = modifiedDate;
        this.modifiedByUserId = modifiedByUserId;
    }

}
