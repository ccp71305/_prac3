package com.inttra.mercury.oceanschedules.process.outbound.preference;

/**
 * Holds a load port and destination port pair found in a subscribers export preferences
 *
 */
public class PortCombination {

    private String loadPortUnloc;
    private String destinationPortUnloc;

    public PortCombination() {
    }

    public PortCombination(String loadPortUnloc, String destinationPortUnloc) {
        this.loadPortUnloc = loadPortUnloc;
        this.destinationPortUnloc = destinationPortUnloc;
    }

    public String getLoadPortUnloc() {
        return loadPortUnloc;
    }

    public void setLoadPortUnloc(String loadPortUnloc) {
        this.loadPortUnloc = loadPortUnloc;
    }

    public String getDestinationPortUnloc() {
        return destinationPortUnloc;
    }

    public void setDestinationPortUnloc(String destinationPortUnloc) {
        this.destinationPortUnloc = destinationPortUnloc;
    }

}
