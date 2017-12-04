package com.inttra.mercury.oceanschedules.util;

/**
 * This enum holds wec lines response attributes for schedule data
 *
 */
public enum WecLinesScheduleDataResponse {

    SCAC("scac"),
    CARRIER_NAME("carrierName"),
    SERVICE_NAME("serviceName"),
    TERMINAL_CUTOFF("terminalCutoff"),
    BK_CUTOFF("bkCutoff"),
    SI_CUTOFF("siCutoff"),
    HAZ_BK_CUTOFF("hazBkCutoff"),
    VGM_CUTOFF("vgmCutoff"),
    REEFER_CUTOFF("reeferCutoff"),
    VESSEL_NAME("vesselName"),
    VOYAGE_NUMBER("voyageNumber"),
    IMO_NUMBER("imoNumber"),
    ORIGIN_UNLOC("originUnloc"),
    ORIGIN_TERMINAL("originTerminal"),
    ORIGIN_DEPARTURE_DATE("originDepartureDate"),
    DESTINATION_UNLOC("destinationUnloc"),
    DESTINATION_TERMINAL("destinationTerminal"),
    DESTINATION_ARRIVAL_DATE("destinationArrivalDate"),
    TRANSIT_DURATION("transitDuration"),
    LEGS("legs");

    private final String attribute;

    private WecLinesScheduleDataResponse(String attribute) {
        this.attribute = attribute;
    }

    public String getAttribute() {
        return attribute;
    }
}
