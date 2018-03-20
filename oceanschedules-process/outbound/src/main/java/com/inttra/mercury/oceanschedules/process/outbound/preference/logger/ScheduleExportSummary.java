package com.inttra.mercury.oceanschedules.process.outbound.preference.logger;

import com.inttra.mercury.oceanschedules.process.outbound.preference.PortCombination;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.apache.commons.lang.StringUtils;

/**
 * Summary of the preferences used and supporting logging during the export process which is to be stored after each export
 *
 */
public class ScheduleExportSummary {

    private ZonedDateTime exportStartTime;
    private LocalDateTime scheduleProcessingStartTime;
    private Set<String> includeCarrierScacs;
    private Set<PortCombination> includePortCombinations;
    private Boolean acceptFutureDepartureDate;
    private int futureDepartureDateWeeksOut;
    private Boolean acceptFutureArrivalDate;
    private Boolean acceptSingleVoyageNumber;
    private Boolean acceptOnlyShortenedScheduleIds;
    private final List<String> messages;

    public ScheduleExportSummary() {
        exportStartTime = ZonedDateTime.now();
        messages = new ArrayList<>();
    }

    public ScheduleExportSummary(LocalDateTime scheduleProcessingStartTime, Set<String> includeCarrierScacs, Set<PortCombination> includePortCombinations,
            Boolean acceptFutureDepartureDate, int futureDepartureDateWeeksOut, Boolean acceptFutureArrivalDate, Boolean acceptSingleVoyageNumber,
            Boolean acceptOnlyShortenedScheduleIds) {
        this();
        this.scheduleProcessingStartTime = scheduleProcessingStartTime;
        this.includeCarrierScacs = includeCarrierScacs;
        this.includePortCombinations = includePortCombinations;
        this.acceptFutureDepartureDate = acceptFutureDepartureDate;
        this.futureDepartureDateWeeksOut = futureDepartureDateWeeksOut;
        this.acceptFutureArrivalDate = acceptFutureArrivalDate;
        this.acceptSingleVoyageNumber = acceptSingleVoyageNumber;
        this.acceptOnlyShortenedScheduleIds = acceptOnlyShortenedScheduleIds;
    }

    public ZonedDateTime getExportStartTime() {
        return exportStartTime;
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

    public List<String> getMessages() {
        return messages;
    }

    public void addMessage(String message) {
        if (!StringUtils.isBlank(message)) {
            messages.add(message);
        }
    }
}
