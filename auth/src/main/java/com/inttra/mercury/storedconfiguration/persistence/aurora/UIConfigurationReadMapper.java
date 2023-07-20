package com.inttra.mercury.storedconfiguration.persistence.aurora;

import com.inttra.mercury.storedconfiguration.model.UIConfigurationEntry;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface UIConfigurationReadMapper {

    @Select("SELECT `name`, `value` FROM `Network`.`UIConfiguration` where name = #{name} ORDER BY lastModifiedTimestamp DESC LIMIT 1")
    UIConfigurationEntry selectSingleConfigurationNamedEntry(@Param("name") String name);

    @Select("SELECT `name`, `value` FROM `Network`.`UIConfiguration`")
    List<UIConfigurationEntry> selectAll();
}
