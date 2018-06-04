package com.inttra.mercury.oceanschedules.process.inbound.util;

public class edifact {
    /**
     * This enum holds the different types of Actions
     */
    public enum EdifactActionType {

        CANCELLATION("1"),
        REPLACE("5"),
        ORIGINAL("9"),
        REISSUE("18");

        private final String attribute;

        private EdifactActionType(String attribute) { this.attribute = attribute; }

        public String getAttribute() { return attribute; }
    }

    /**
     * This enum holds the different types of Dates
     */
    public enum EdifactDateType {

        ESTIMATED_ARRIVAL_DATE("132"),
        ACTUAL_ARRIVAL_DATE("178"),
        ESTIMATED_DEPARTURE_DATE("133"),
        ACTUAL_DEPARTURE_DATE("186");

        private final String attribute;

        private EdifactDateType(String attribute) { this.attribute = attribute; }

        public String getAttribute() { return attribute; }
    }

    /**
     * This enum hold the different types of Ports
     */
    public enum EdifactPortType {

        PLACE_OF_DELIVERY("7"),
        PORT_OF_LOADING("9"),
        PLACE_OF_RECEIPT("88"),
        PORT_OF_DISCHARGE("11");

        private final String attribute;

        private EdifactPortType(String attribute) {
            this.attribute = attribute;
        }

        public String getAttribute() {
            return attribute;
        }
    }

    /**
     * This enum holds the different types of Voyage Numbers
     */
    public enum EdifactVoyageType {
        VOYAGE_NUMBER_TYPE("VON"),
        ALTERNATE_VOYAGE_NUMBER_TYPE("ZZZ");

        private final String attribute;

        private EdifactVoyageType(String attribute) { this.attribute = attribute; }

        public String getAttribute() { return attribute; }
    }
}
