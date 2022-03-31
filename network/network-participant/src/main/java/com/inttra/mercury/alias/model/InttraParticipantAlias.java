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
public class InttraParticipantAlias {

    private BigDecimal aliasId;
    private BigDecimal aliasEntityId ;
    private String alias;
    private BigDecimal deleted;
    private Date createdDate;
    private Date modifiedDate;
    private BigDecimal modifiedByUserId;

}
