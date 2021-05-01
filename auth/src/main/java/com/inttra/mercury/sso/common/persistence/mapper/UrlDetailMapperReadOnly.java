package com.inttra.mercury.sso.common.persistence.mapper;

import com.inttra.mercury.sso.common.model.UrlDetail;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface UrlDetailMapperReadOnly {

    @Select("SELECT component, baseurl, appName, appNameRequired, `function`, functionRequired, appendSlashAtEnd " +
            "FROM Network.SSO_UrlMapping where active = 1")
    @Results(id = "UrlMappingResults" , value = {
            @Result(column = "component", property = "component"),
            @Result(column = "baseurl", property = "baseUrl"),
            @Result(column = "appName", property = "appName"),
            @Result(column = "appNameRequired", property = "appNameRequired", javaType = Boolean.class),
            @Result(column = "function", property = "function"),
            @Result(column = "functionRequired", property = "functionRequired", javaType = Boolean.class),
            @Result(column = "appendSlashAtEnd", property = "appendSlashAtEnd", javaType = Boolean.class)
    })
    List<UrlDetail> getAllUrlMappingDetails();
}
