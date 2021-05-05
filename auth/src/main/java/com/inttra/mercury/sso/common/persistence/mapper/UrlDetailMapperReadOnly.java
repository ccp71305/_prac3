package com.inttra.mercury.sso.common.persistence.mapper;

import com.inttra.mercury.sso.common.model.UrlDetail;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.Date;
import java.util.List;

public interface UrlDetailMapperReadOnly {

    @Select("SELECT id, component, baseurl, appName, appNameRequired, `function`, functionRequired, appendSlashAtEnd," +
            " active, createdDate, createdBy, lastModifiedDate, lastModifiedBy" +
            " FROM Network.SSO_UrlMapping where active = 1")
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
    List<UrlDetail> getAllUrlMappingDetails();

    @Select("SELECT id, component, baseurl, appName, appNameRequired, `function`, functionRequired, appendSlashAtEnd," +
            " active, createdDate, createdBy, lastModifiedDate, lastModifiedBy" +
            " FROM Network.SSO_UrlMapping where active = 1 and component = #{component}")
    @ResultMap("UrlMappingResults")
    List<UrlDetail> getUrlMappingByComponentName(@Param("component") String component);

    @Select("SELECT id, component, baseurl, appName, appNameRequired, `function`, functionRequired, appendSlashAtEnd," +
            " active, createdDate, createdBy, lastModifiedDate, lastModifiedBy" +
            " FROM Network.SSO_UrlMapping where active = 1 and id = #{id}")
    @ResultMap("UrlMappingResults")
    UrlDetail getUrlMappingById(@Param("id") int id);

}
