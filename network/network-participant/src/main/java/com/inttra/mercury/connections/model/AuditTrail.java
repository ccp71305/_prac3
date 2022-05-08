package com.inttra.mercury.connections.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AuditTrail {
    private BigDecimal auditTrailId;
    private BigDecimal entityId;
    private BigDecimal entityTypeId;
    private String loginName;
    private BigDecimal sessionContextTypeId;
    private String hostName;
    private Date createdDate;
}
