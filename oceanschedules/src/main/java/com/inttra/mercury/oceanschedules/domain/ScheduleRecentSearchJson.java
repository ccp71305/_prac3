package com.inttra.mercury.oceanschedules.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;

/**
 * Created by xwa001 on 5/10/2017.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleRecentSearchJson {
    private Long id;
    private Integer userId;
    private SearchType searchType;
    private String recentSearchJson;
    private Timestamp lastModifiedTimestamp;
}
