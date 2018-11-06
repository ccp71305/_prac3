package com.inttra.mercury.oceanschedules.process.outbound.preference.model;

import com.inttra.mercury.oceanschedules.process.outbound.preference.PortCombination;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Set;

/**
 *
 *
 */
public class ScheduleExportRequest implements Serializable {

    private LocalDateTime scheduleProcessingStartTime;
    private Boolean receiveDeltaSchedules;
    private ExportTimeTable exportTimeTable;
    private DayOfWeek dayOfWeek;
    private Set<String> excludeCarrierScacs;
    private Set<PortCombination> includePortCombinations;
    private Boolean acceptFutureDepartureDate;
    private Integer futureDepartureDateWeeksOut;
    private Boolean acceptFutureArrivalDate;
    private Boolean acceptSingleVoyageNumber;
    private Boolean acceptOnlyShortenedScheduleIds;
    private Integer transactionsPerFile;
    private Boolean acceptAlias;
    private Boolean acceptEstimatedDate;


    public ScheduleExportRequest() {
    }

    public LocalDateTime getScheduleProcessingStartTime() {
        return scheduleProcessingStartTime;
    }

    public void setScheduleProcessingStartTime(LocalDateTime scheduleProcessingStartTime) {
        this.scheduleProcessingStartTime = scheduleProcessingStartTime;
    }

    public Boolean getReceiveDeltaSchedules() {
        return receiveDeltaSchedules;
    }

    public void setReceiveDeltaSchedules(Boolean receiveDeltaSchedules) {
        this.receiveDeltaSchedules = receiveDeltaSchedules;
    }

    public ExportTimeTable getExportTimeTable() {
        return exportTimeTable;
    }

    public void setExportTimeTable(ExportTimeTable exportTimeTable) {
        this.exportTimeTable = exportTimeTable;
    }

    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(DayOfWeek dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public Set<String> getExcludeCarrierScacs() {
        return excludeCarrierScacs;
    }

    public void setExcludeCarrierScacs(Set<String> excludeCarrierScacs) {
        this.excludeCarrierScacs = excludeCarrierScacs;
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

    public Integer getFutureDepartureDateWeeksOut() {
        return futureDepartureDateWeeksOut;
    }

    public void setFutureDepartureDateWeeksOut(Integer futureDepartureDateWeeksOut) {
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

    public void setTransactionsPerFile(Integer transactionsPerFile) {
        this.transactionsPerFile = transactionsPerFile;
    }

    public Boolean getAcceptAlias() {
        return acceptAlias;
    }

    public void setAcceptAlias(Boolean acceptAlias) {
        this.acceptAlias = acceptAlias;
    }

    public Boolean getAcceptEstimatedDate() {
        return acceptEstimatedDate;
    }

    public void setAcceptEstimatedDate(Boolean acceptEstimatedDate) {
        this.acceptEstimatedDate = acceptEstimatedDate;
    }

    @Override
    public String toString() {
        return "ScheduleExportRequest{" + "scheduleProcessingStartTime=" + scheduleProcessingStartTime + ", receiveDeltaSchedules=" + receiveDeltaSchedules +
                ", exportTimeTable=" + exportTimeTable + ", dayOfWeek=" + dayOfWeek + ", excludeCarrierScacs=" + excludeCarrierScacs +
                ", includePortCombinations=" + includePortCombinations + ", acceptFutureDepartureDate=" + acceptFutureDepartureDate +
                ", futureDepartureDateWeeksOut=" + futureDepartureDateWeeksOut + ", acceptFutureArrivalDate=" + acceptFutureArrivalDate +
                ", acceptSingleVoyageNumber=" + acceptSingleVoyageNumber + ", acceptOnlyShortenedScheduleIds=" + acceptOnlyShortenedScheduleIds +
                ", transactionsPerFile=" + transactionsPerFile + '}';
    }

}
