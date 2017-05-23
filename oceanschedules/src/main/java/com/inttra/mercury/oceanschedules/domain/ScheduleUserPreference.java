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
public class ScheduleUserPreference {
    private Integer userId;
    private String userPreferenceJson;
    private Timestamp lastModifiedTimestamp;
}
