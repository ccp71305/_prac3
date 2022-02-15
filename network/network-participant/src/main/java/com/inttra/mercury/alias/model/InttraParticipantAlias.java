package com.inttra.mercury.alias.model;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
public class InttraParticipantAlias {

    private BigDecimal aliasId;
    private BigDecimal aliasEntityId ;
    private String alias;
    private BigDecimal deleted;
    private Date createdDate;
    private Date modifiedDate;
    private BigDecimal modifiedByUserId;

    public InttraParticipantAlias(BigDecimal aliasId, BigDecimal aliasEntityId, String alias, BigDecimal deleted, Date createdDate, Date modifiedDate, BigDecimal modifiedByUserId) {
        this.aliasId = aliasId;
        this.aliasEntityId = aliasEntityId;
        this.alias = alias;
        this.deleted = deleted;
        this.createdDate = createdDate;
        this.modifiedDate = modifiedDate;
        this.modifiedByUserId = modifiedByUserId;
    }

}
