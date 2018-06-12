package com.inttra.mercury.oceanschedules.translator.spil;

/**
 * This enum holds wec lines response attributes for schedule data
 *
 */
public enum SpilScheduleDataResponse {

    DATA("data"),
    SERVICES("services"),
    BK_CUTOFF("bkCutoff"),
    VGM_CUTOFF("vgmCutoff"),
    ORIGIN_TERMINAL("originTerminal"),
    VESSEL_NAME("vesselName"),
    TERMINAL_CUTOFF("terminalCutoff"),
    SI_CUTOFF("siCutoff"),
    VOYAGE_NUMBER("voyageNumber"),
    DESTINATION_TERMINAL("destinationTerminal"),
    SERVICE_NAME("serviceName"),
    REEFER_CUTOFF("reeferCutoff"),
    IMO_NUMBER("imoNumber"),
    HAZ_BK_CUTOFF("hazBkCutoff"),
    SCAC("scac"),
    ORIGIN_UNLOC("originUnloc"),
    TRANSIT_DURATION("transitDuration"),
    CARRIER_NAME("carrierName"),
    LEGS("legs"),
    DESTINATION_ARRIVAL_DATE("destinationArrivalDate"),
    ORIGIN_DEPARTURE_DATE("originDepartureDate"),
    DESTINATION_UNLOC("destinationUnloc");

    private final String attribute;

    private SpilScheduleDataResponse(String attribute) {
        this.attribute = attribute;
    }

    public String getAttribute() {
        return attribute;
    }
}
