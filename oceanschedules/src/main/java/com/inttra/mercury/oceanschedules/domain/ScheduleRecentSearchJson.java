package com.inttra.mercury.oceanschedules.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleRecentSearchJson {
    private Integer userId;
    private SearchType searchType;
    private String recentSearchJson;
    private Timestamp lastModifiedTimestamp;
}
