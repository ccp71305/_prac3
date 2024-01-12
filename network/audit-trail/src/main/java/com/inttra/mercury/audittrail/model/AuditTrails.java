package com.inttra.mercury.audittrail.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder()
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuditTrails {
    private long total;
    private int batchsize;
    private List<AuditTrail> results;
}
