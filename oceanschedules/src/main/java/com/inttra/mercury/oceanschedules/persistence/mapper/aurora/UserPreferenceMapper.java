package com.inttra.mercury.oceanschedules.persistence.mapper.aurora;

import com.inttra.mercury.oceanschedules.domain.ScheduleUserPreference;
import org.apache.ibatis.annotations.*;

public interface UserPreferenceMapper {

    @Select("SELECT `userId`, `userPreferenceJson`, `lastModifiedTimestamp` " +
            "FROM `Network`.`ScheduleUserPreference` " +
            "WHERE userId = #{userId}")
    @Results(value = {
            @Result(column = "userId", property = "userId"),
            @Result(column = "recentSearchJson", property = "recentSearchJson"),
            @Result(column = "lastModifiedTimestamp", property = "lastModifiedTimestamp")
    })
    ScheduleUserPreference select(
            @Param("userId") Integer userId
    );

    @Insert("INSERT INTO `Network`.`ScheduleUserPreference` (`userId`, `userPreferenceJson`) " +
            "VALUES (#{userId}, #{userPreferenceJson}) " +
            "ON DUPLICATE KEY UPDATE userPreferenceJson = #{userPreferenceJson}, lastModifiedTimestamp = CURRENT_TIMESTAMP")
    @Options(useGeneratedKeys = true)
    void insertOrUpdate(ScheduleUserPreference scheduleUserPreference);

    @Delete("DELETE FROM `Network`.`ScheduleUserPreference` " +
            "WHERE userId = #{userId}")
    void delete(@Param("userId") Integer userId);

}
