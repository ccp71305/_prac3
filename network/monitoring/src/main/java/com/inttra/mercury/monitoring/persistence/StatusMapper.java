package com.inttra.mercury.monitoring.persistence;

import com.inttra.mercury.monitoring.model.ApplicationStatus;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface StatusMapper {

    @Insert("INSERT INTO ApplicationStatus (" +
            "applicationName, status, statusDate, active, display, createdDate, createdBy, lastModifiedDate, lastModifiedBy" +
            ") VALUES (" +
            "#{applicationName}, #{status}, #{statusDate}, #{active}, #{display}, #{createdDate}, #{createdBy}, #{lastModifiedDate}, #{lastModifiedBy}" +
            ")")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertApplicationStatus(ApplicationStatus applicationStatus);

    @Select("SELECT id, applicationName, status, statusDate, active, display, createdDate, createdBy, lastModifiedDate, lastModifiedBy FROM ApplicationStatus")
    List<ApplicationStatus> selectAllApplicationStatus();

    @Select("SELECT id, applicationName, status, statusDate, active, display, createdDate, createdBy, lastModifiedDate, lastModifiedBy FROM ApplicationStatus WHERE id = #{id}")
    ApplicationStatus getApplicationStatusByID(int id);

    @Select("SELECT id, applicationName, status, statusDate, active, display, createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
            "FROM ApplicationStatus " +
            "WHERE " +
            "applicationName = #{applicationName} AND" +
            "status = #{status} AND" +
            "active = #{active} AND" +
            "display = #{display}")
    List<ApplicationStatus> getApplicationStatus(String applicationName, String status, Boolean active, Boolean display);

    @Update("UPDATE ApplicationStatus SET " +
            "applicationName = #{applicationName}, " +
            "status = #{status}, " +
            "statusDate = #{statusDate}, " +
            "active = #{active}, " +
            "display = #{display}, " +
            "createdDate = #{createdDate}, " +
            "createdBy = #{createdBy}, " +
            "lastModifiedDate = #{lastModifiedDate}, " +
            "lastModifiedBy = #{lastModifiedBy} " +
            "WHERE id = #{id}")
    int updateApplicationStatus(ApplicationStatus applicationStatus);

    @Delete("DELETE FROM ApplicationStatus WHERE id = #{id}")
    int deleteApplicationStatus(Integer id);
}