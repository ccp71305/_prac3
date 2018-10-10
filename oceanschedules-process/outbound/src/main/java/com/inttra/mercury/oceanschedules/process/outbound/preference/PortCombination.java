package com.inttra.mercury.oceanschedules.process.outbound.preference;

import java.io.Serializable;

/**
 * Holds a load port and destination port pair found in a subscribers export preferences
 */
public class PortCombination implements Serializable {

    private String scac;
    private String loadPortUnloc;
    private String destinationPortUnloc;

    public PortCombination() {
    }

    public PortCombination(String scac, String loadPortUnloc, String destinationPortUnloc) {
        this.scac = scac;
        this.loadPortUnloc = loadPortUnloc;
        this.destinationPortUnloc = destinationPortUnloc;
    }

    public String getScac() {
        return scac;
    }

    public void setScac(String scac) {
        this.scac = scac;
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

    @Override
    public String toString() {
        return "PortCombination{" +
                "scac='" + scac + '\'' +
                ", loadPortUnloc='" + loadPortUnloc + '\'' +
                ", destinationPortUnloc='" + destinationPortUnloc + '\'' +
                '}';
    }
}
