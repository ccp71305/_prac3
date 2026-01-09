package com.inttra.mercury.configurationservice.persistence.aurora;

import com.inttra.mercury.configurationservice.model.UIConfigurationEntry;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface UIConfigurationMapper {

    @Select("SELECT `name`, `value` FROM `UIConfiguration`")
    @Results({
        @Result(property = "name", column = "name"),
        @Result(property = "value", column = "value")
    })
    List<UIConfigurationEntry> selectAll();

    @Select("SELECT `name`, `value` FROM `UIConfiguration` where name like '%bot%'")
    @Results({
            @Result(property = "name", column = "name"),
            @Result(property = "value", column = "value")
    })
    List<UIConfigurationEntry> selectChatbotConfig();

    @Select("SELECT `name`, `value` FROM `Network`.`UIConfiguration` where name = #{name} ORDER BY lastModifiedTimestamp DESC LIMIT 1")
    UIConfigurationEntry selectSingleConfigurationNamedEntry(@Param("name") String name);

    @Update("UPDATE `Network`.`UIConfiguration` ui set ui.`value` = #{value} WHERE ui.`name` = #{name}")
    void updateUIConfigurationEntry(UIConfigurationEntry uiConfigurationEntry);
}
