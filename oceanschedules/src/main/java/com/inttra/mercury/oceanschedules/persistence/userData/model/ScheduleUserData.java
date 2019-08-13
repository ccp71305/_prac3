package com.inttra.mercury.oceanschedules.persistence.userData.model;

import com.inttra.mercury.oceanschedules.util.UserDataType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleUserData {
    private Integer userId;
    private UserDataType userDataType;
    private String content;
    private Timestamp lastModifiedTimestamp;
}
