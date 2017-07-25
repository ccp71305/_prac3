package com.inttra.mercury.oceanschedules.persistence.mapper.aurora;

import com.inttra.mercury.oceanschedules.domain.UIConfigurationEntry;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface UIConfigurationMapper {

    @Select("SELECT `name`, `value` FROM `Network`.`ApplicationConfiguration`")
    @Results({
        @Result(property = "name", column = "name"),
        @Result(property = "value", column = "value")
    })
    List<UIConfigurationEntry> select();
}
