package com.inttra.mercury.oceanschedules.process.outbound.preference.model;

import com.inttra.mercury.oceanschedules.process.outbound.preference.PortCombination;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Set;

/**
 *
 *
 */
public class ScheduleExportRequest implements Serializable {

    private LocalDateTime scheduleProcessingStartTime;
    private Set<String> includeCarrierScacs;
    private Set<PortCombination> includePortCombinations;
    private Boolean acceptFutureDepartureDate;
    private Integer futureDepartureDateWeeksOut;
    private Boolean acceptFutureArrivalDate;
    private Boolean acceptSingleVoyageNumber;
    private Boolean acceptOnlyShortenedScheduleIds;
    private Integer transactionsPerFile;

    public ScheduleExportRequest() {
    }

    public LocalDateTime getScheduleProcessingStartTime() {
        return scheduleProcessingStartTime;
    }

    public void setScheduleProcessingStartTime(LocalDateTime scheduleProcessingStartTime) {
        this.scheduleProcessingStartTime = scheduleProcessingStartTime;
    }

    public Set<String> getIncludeCarrierScacs() {
        return includeCarrierScacs;
    }

    public void setIncludeCarrierScacs(Set<String> includeCarrierScacs) {
        this.includeCarrierScacs = includeCarrierScacs;
    }

    public Set<PortCombination> getIncludePortCombinations() {
        return includePortCombinations;
    }

    public void setIncludePortCombinations(Set<PortCombination> includePortCombinations) {
        this.includePortCombinations = includePortCombinations;
    }

    public Boolean getAcceptFutureDepartureDate() {
        return acceptFutureDepartureDate;
    }

    public void setAcceptFutureDepartureDate(Boolean acceptFutureDepartureDate) {
        this.acceptFutureDepartureDate = acceptFutureDepartureDate;
    }

    public int getFutureDepartureDateWeeksOut() {
        return futureDepartureDateWeeksOut;
    }

    public void setFutureDepartureDateWeeksOut(int futureDepartureDateWeeksOut) {
        this.futureDepartureDateWeeksOut = futureDepartureDateWeeksOut;
    }

    public Boolean getAcceptFutureArrivalDate() {
        return acceptFutureArrivalDate;
    }

    public void setAcceptFutureArrivalDate(Boolean acceptFutureArrivalDate) {
        this.acceptFutureArrivalDate = acceptFutureArrivalDate;
    }

    public Boolean getAcceptSingleVoyageNumber() {
        return acceptSingleVoyageNumber;
    }

    public void setAcceptSingleVoyageNumber(Boolean acceptSingleVoyageNumber) {
        this.acceptSingleVoyageNumber = acceptSingleVoyageNumber;
    }

    public Boolean getAcceptOnlyShortenedScheduleIds() {
        return acceptOnlyShortenedScheduleIds;
    }

    public void setAcceptOnlyShortenedScheduleIds(Boolean acceptOnlyShortenedScheduleIds) {
        this.acceptOnlyShortenedScheduleIds = acceptOnlyShortenedScheduleIds;
    }

    public Integer getTransactionsPerFile() {
        return transactionsPerFile;
    }

    public void setTransactionsPerFile(Integer transactionsPerFile){
        this.transactionsPerFile = transactionsPerFile;
    }

    @Override
    public String toString() {
        return "ScheduleExportRequest{" +
                "scheduleProcessingStartTime=" + scheduleProcessingStartTime +
                ", includeCarrierScacs=" + includeCarrierScacs +
                ", includePortCombinations=" + includePortCombinations +
                ", acceptFutureDepartureDate=" + acceptFutureDepartureDate +
                ", futureDepartureDateWeeksOut=" + futureDepartureDateWeeksOut +
                ", acceptFutureArrivalDate=" + acceptFutureArrivalDate +
                ", acceptSingleVoyageNumber=" + acceptSingleVoyageNumber +
                ", acceptOnlyShortenedScheduleIds=" + acceptOnlyShortenedScheduleIds +
                '}';
    }
}
