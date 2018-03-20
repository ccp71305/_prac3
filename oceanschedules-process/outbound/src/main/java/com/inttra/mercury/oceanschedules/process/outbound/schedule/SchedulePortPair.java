package com.inttra.mercury.oceanschedules.process.outbound.schedule;

import java.time.LocalDateTime;

/**
 * Schedule port pair object containing schedule data ingested and stored from os-inbound schedule processing
 *
 */
public class SchedulePortPair {

    private String id;
    private String shortenedId;
    private String voyageNumber;
    private String destinationPortUnCode;
    private String loadPortUnCode;
    private LocalDateTime departureDate;
    private LocalDateTime arrivalDate;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getShortenedId() {
        return shortenedId;
    }

    public void setShortenedId(String shortenedId) {
        this.shortenedId = shortenedId;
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

    public LocalDateTime getDepartureDate() {
        return departureDate;
    }

    public void setDepartureDate(LocalDateTime departureDate) {
        this.departureDate = departureDate;
    }

    public LocalDateTime getArrivalDate() {
        return arrivalDate;
    }

    public void setArrivalDate(LocalDateTime arrivalDate) {
        this.arrivalDate = arrivalDate;
    }
}
