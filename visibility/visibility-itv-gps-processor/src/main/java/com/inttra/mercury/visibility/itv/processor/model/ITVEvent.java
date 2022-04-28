package com.inttra.mercury.visibility.itv.processor.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown=true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ITVEvent {
    private List<Upsert> upserts;
    private String messageId;
    private AuditDetails auditDetails;
}
