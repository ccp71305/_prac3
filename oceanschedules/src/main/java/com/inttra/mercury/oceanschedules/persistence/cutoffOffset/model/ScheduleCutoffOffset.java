package com.inttra.mercury.oceanschedules.persistence.cutoffOffset.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * persistence layer object supporting cutoff offsets
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ScheduleCutoffOffset {
    private int Id;
    private String scac;                // Carrier's scac code
    private String unloc;               // UNECE Location code
    private int terminalCutoff;         // offset for terminal cutoff
}

