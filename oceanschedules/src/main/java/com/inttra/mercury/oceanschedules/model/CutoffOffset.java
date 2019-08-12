package com.inttra.mercury.oceanschedules.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;

/**
 * rest contract object supporting cutoff offsets
 *
 */
@Data
public class CutoffOffset implements Serializable {

    private String scac;		    // Carrier's scac code
    private String unloc;		// UNECE Location code
    private int terminalCutoffOffset;     // Terminal Cutoff Offset

    @Data
    @AllArgsConstructor
    public static class OSProcessStatus {
        private String status;
        private String submissionTimestamp;
    }
}
