package com.inttra.mercury.oceanschedules.rto;

import lombok.Data;

/**
 * rest contract object supporting cutoff offsets
 *
 */
@Data
public class CutoffOffset {
    private String scac;		    // Carrier's scac code
    private String unLocode;		// UNECE Location code
    private int terminalCutoff;     // Terminal Cutoff Offset
}
