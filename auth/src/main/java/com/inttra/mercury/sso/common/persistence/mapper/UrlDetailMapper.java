package com.inttra.mercury.sso.common.persistence.mapper;

import com.inttra.mercury.sso.common.model.UrlDetail;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.Date;

public interface UrlDetailMapper {

    @Insert("INSERT INTO Network.SSO_UrlMapping (component, baseurl, appName, appNameRequired, `function`, functionRequired, " +
            " appendSlashAtEnd, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)" +
            " VALUES(#{um.component, jdbcType=VARCHAR}, #{um.baseUrl, jdbcType=VARCHAR}, #{um.appName, jdbcType=VARCHAR}, " +
            " #{um.appNameRequired, jdbcType=TINYINT}, #{um.function, jdbcType=VARCHAR}, #{um.functionRequired, jdbcType=TINYINT}, " +
            " #{um.appendSlashAtEnd, jdbcType=TINYINT}, #{um.active, jdbcType=TINYINT}, CURRENT_TIMESTAMP, #{um.createdBy, jdbcType=VARCHAR}, " +
            " CURRENT_TIMESTAMP, #{um.lastModifiedBy, jdbcType=VARCHAR})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertUrlMapping(@Param("um") UrlDetail urlmapping);


    @Select("SELECT id, component, baseurl, appName, appNameRequired, `function`, functionRequired, appendSlashAtEnd " +
            " active, createdDate, createdBy, lastModifiedDate, lastModifiedBy" +
            " FROM Network.SSO_UrlMapping where active = 1 and id = #{id}")
    @Results(id = "UrlMappingResults" , value = {
            @Result(column = "id", property = "id", id = true),
            @Result(column = "component", property = "component"),
            @Result(column = "baseurl", property = "baseUrl"),
            @Result(column = "appName", property = "appName"),
            @Result(column = "appNameRequired", property = "appNameRequired", javaType = Boolean.class),
            @Result(column = "function", property = "function"),
            @Result(column = "functionRequired", property = "functionRequired", javaType = Boolean.class),
            @Result(column = "appendSlashAtEnd", property = "appendSlashAtEnd", javaType = Boolean.class),
            @Result(column = "active", property = "active", javaType = Boolean.class),
            @Result(column = "createdDate", property = "createdDate", javaType = Date.class),
            @Result(column = "createdBy", property = "createdBy"),
            @Result(column = "lastModifiedDate", property = "lastModifiedDate", javaType = Date.class),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy")
    })
    UrlDetail getUrlMappingById(@Param("id") int id);

    @Delete("DELETE FROM Network.SSO_UrlMapping WHERE id=#{id}")
    void deleteUrlMapping(@Param("id") int id);

    @Update("UPDATE Network.SSO_UrlMapping " +
            "SET component=#{um.component, jdbcType=VARCHAR}, " +
            "baseurl=#{um.baseUrl, jdbcType=VARCHAR}, " +
            "appName=#{um.appName, jdbcType=VARCHAR}, " +
            "appNameRequired=#{um.appNameRequired, jdbcType=TINYINT}, " +
            "`function`=#{um.function, jdbcType=VARCHAR}, " +
            "functionRequired=#{um.functionRequired, jdbcType=TINYINT}, " +
            "appendSlashAtEnd=#{um.appendSlashAtEnd, jdbcType=TINYINT}, " +
            "active=#{um.active, jdbcType=TINYINT}, " +
            "createdDate=#{um.createdDate, jdbcType=DATE}, " +
            "createdBy=#{um.createdBy, jdbcType=DATE}, " +
            "lastModifiedDate=CURRENT_TIMESTAMP, " +
            "lastModifiedBy=#{um.lastModifiedBy, jdbcType=VARCHAR} " +
            "WHERE id=#{id}")
    void updateUrlMapping(@Param("um") UrlDetail urlmapping);

}
