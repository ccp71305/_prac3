package com.inttra.mercury.oceanschedules.rto;

import java.io.Serializable;
import lombok.Data;

/**
 * rest contract object supporting cutoff offsets
 *
 */
@Data
public class CutoffOffset implements Serializable {

    private String scac;		    // Carrier's scac code
    private String unloc;		// UNECE Location code
    private int terminalCutoffOffset;     // Terminal Cutoff Offset
}
