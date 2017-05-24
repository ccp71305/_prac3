package com.inttra.mercury.oceanschedules.rto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = {"origin", "destination", "startDate", "weeksOut", "searchByType"})
public class LocationSearch {
    
    /**
     * search criteria
     **/
    private String origin;
    private String destination;
    private Date startDate;
    private Integer weeksOut;
    private SearchByType searchByType;

    /**
     * for display
     **/
    private String originPort;
    private String destinationPort;
    private List<String> scacs;
    private List<String> services;
    private Date updateTimestamp;
    private Boolean directSearchesOnly;

    /**
     * search date type
     * Do not change enum type name, front end use string and mapping to enum implicitly by jersey
     **/
    public enum SearchByType {
        ByDepartureDate, ByArrivalDate, ByCutOffDate
    }

}
