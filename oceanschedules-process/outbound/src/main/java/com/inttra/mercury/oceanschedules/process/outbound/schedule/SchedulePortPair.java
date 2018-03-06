package com.inttra.mercury.oceanschedules.process.outbound.schedule;

import java.time.ZonedDateTime;

/**
 * Schedule port pair object containing schedule data ingested and stored from os-inbound schedule processing
 *
 */
public class SchedulePortPair {

    private String id;
    private String voyageNumber;
    private String destinationPortUnCode;
    private String loadPortUnCode;
    private ZonedDateTime departureDate;
    private ZonedDateTime arrivalDate;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getVoyageNumber() {
        return voyageNumber;
    }

    public void setVoyageNumber(String voyageNumber) {
        this.voyageNumber = voyageNumber;
    }

    public String getDestinationPortUnCode() {
        return destinationPortUnCode;
    }

    public void setDestinationPortUnCode(String destinationPortUnCode) {
        this.destinationPortUnCode = destinationPortUnCode;
    }

    public String getLoadPortUnCode() {
        return loadPortUnCode;
    }

    public void setLoadPortUnCode(String loadPortUnCode) {
        this.loadPortUnCode = loadPortUnCode;
    }

    public ZonedDateTime getDepartureDate() {
        return departureDate;
    }

    public void setDepartureDate(ZonedDateTime departureDate) {
        this.departureDate = departureDate;
    }

    public ZonedDateTime getArrivalDate() {
        return arrivalDate;
    }

    public void setArrivalDate(ZonedDateTime arrivalDate) {
        this.arrivalDate = arrivalDate;
    }

}
