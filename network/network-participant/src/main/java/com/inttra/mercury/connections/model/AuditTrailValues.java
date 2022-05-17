package com.inttra.mercury.connections.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AuditTrailValues {

    private BigDecimal auditTrailId;
    private String action;
    private String fieldName;
    private String fieldValue;
    private String tableName;
    private String tableColumnName;
}
