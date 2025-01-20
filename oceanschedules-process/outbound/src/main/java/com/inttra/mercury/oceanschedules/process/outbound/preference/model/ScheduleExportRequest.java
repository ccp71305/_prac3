package com.inttra.mercury.oceanschedules.process.outbound.preference.model;

import com.inttra.mercury.oceanschedules.process.outbound.preference.PortCombination;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Set;

/**
 *
 *
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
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
    private String customAdapter;
    private Set<String> includedLoadPortTypes;
    private Set<String> includedDestinationPortTypes;
    private Boolean includeRoroBb;
}
