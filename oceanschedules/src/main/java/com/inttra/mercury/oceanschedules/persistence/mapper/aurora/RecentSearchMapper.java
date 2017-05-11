package com.inttra.mercury.oceanschedules.persistence.mapper.aurora;

import com.inttra.mercury.oceanschedules.domain.ScheduleRecentSearchJson;
import com.inttra.mercury.oceanschedules.domain.SearchType;
import org.apache.ibatis.annotations.*;
import org.apache.ibatis.type.EnumTypeHandler;

public interface RecentSearchMapper {

    @Select("SELECT `userId`, `searchType`, `recentSearchJson`, `lastModifiedTimestamp` " +
            "FROM `Network`.`ScheduleRecentSearch` " +
            "WHERE userId = #{userId} and searchType = #{searchType}")
    @Results(value = {
            @Result(column = "userId", property = "userId"),
            @Result(column = "searchType", property = "searchType", typeHandler = EnumTypeHandler.class),
            @Result(column = "recentSearchJson", property = "recentSearchJson"),
            @Result(column = "lastModifiedTimestamp", property = "lastModifiedTimestamp")
    })
    ScheduleRecentSearchJson select(
            @Param("userId") Integer userId,
            @Param("searchType") SearchType searchType
    );

    @Insert("INSERT INTO `Network`.`ScheduleRecentSearch` (`userId`, `searchType`, `recentSearchJson`) " +
            "VALUES (#{userId}, #{searchType}, #{recentSearchJson}) " +
            "ON DUPLICATE KEY UPDATE recentSearchJson = #{recentSearchJson}, lastModifiedTimestamp = CURRENT_TIMESTAMP")
    @Options(useGeneratedKeys = true)
    void insertOrUpdate(ScheduleRecentSearchJson scheduleRecentSearchJson);

    @Delete("DELETE FROM `Network`.`ScheduleRecentSearch` " +
            "WHERE userId = #{userId} and searchType = #{searchType}")
    void delete(@Param("userId") Integer userId, @Param("searchType")SearchType searchType);
}
