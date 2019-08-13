package com.inttra.mercury.oceanschedules.persistence.userData;

import com.inttra.mercury.oceanschedules.persistence.userData.model.ScheduleUserData;
import com.inttra.mercury.oceanschedules.util.UserDataType;
import org.apache.ibatis.annotations.*;
import org.apache.ibatis.type.EnumTypeHandler;

public interface UserDataMapper {

    @Select("SELECT `userId`, `userDataType`, `content`, `lastModifiedTimestamp` " +
            "FROM `Network`.`ScheduleUserData` " +
            "WHERE userId = #{userId} and userDataType = #{userDataType}")
    @Results(value = {
            @Result(column = "userId", property = "userId"),
            @Result(column = "userDataType", property = "userDataType", typeHandler = EnumTypeHandler.class),
            @Result(column = "content", property = "content"),
            @Result(column = "lastModifiedTimestamp", property = "lastModifiedTimestamp")
    })
    ScheduleUserData select(
            @Param("userId") Integer userId,
            @Param("userDataType") UserDataType userDataType
    );

    @Insert("INSERT INTO `Network`.`ScheduleUserData` (`userId`, `userDataType`, `content`) " +
            "VALUES (#{userId}, #{userDataType}, #{content}) " +
            "ON DUPLICATE KEY UPDATE content = #{content}, lastModifiedTimestamp = CURRENT_TIMESTAMP")
    @Options(useGeneratedKeys = true)
    void insertOrUpdate(ScheduleUserData scheduleUserData);

    @Delete("DELETE FROM `Network`.`ScheduleUserData` " +
            "WHERE userId = #{userId} and userDataType = #{userDataType}")
    void delete(@Param("userId") Integer userId, @Param("userDataType")UserDataType userDataType);
}
