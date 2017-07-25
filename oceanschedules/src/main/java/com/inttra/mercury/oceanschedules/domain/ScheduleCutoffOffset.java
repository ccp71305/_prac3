package com.inttra.mercury.oceanschedules.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.model.Identifier;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * persistence layer object supporting cutoff offsets
 *
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ScheduleCutoffOffset {
    private int Id;
    private String scac;                // Carrier's scac code
    private String unLocode;            // UNECE Location code
    private int terminalCutoff;         // offset for terminal cutoff
}

