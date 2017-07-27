package com.inttra.mercury.configurationservice.persistence.aurora;

import com.inttra.mercury.configurationservice.domain.UIConfigurationEntry;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface UIConfigurationMapper {

    @Select("SELECT `name`, `value` FROM `Network`.`UIConfiguration`")
    @Results({
        @Result(property = "name", column = "name"),
        @Result(property = "value", column = "value")
    })
    List<UIConfigurationEntry> selectAll();
}
