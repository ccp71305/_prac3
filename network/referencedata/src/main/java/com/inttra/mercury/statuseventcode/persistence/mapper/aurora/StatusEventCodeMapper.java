package com.inttra.mercury.statuseventcode.persistence.mapper.aurora;

import com.inttra.mercury.statuseventcode.model.StatusEventCode;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface StatusEventCodeMapper {

    @Select({"SELECT eventCode, description, classifier, ",
            "FROM StatusEventCode",
            "WHERE active = true"})
    @Results(id="StatusEventCodeResult", value = {
            @Result(column = "eventCode", property = "eventCode", id = true),
            @Result(column = "description", property = "description"),
            @Result(column = "classifier", property = "classifier")
    })
    List<StatusEventCode> selectAll();

    @Select({"SELECT eventCode, description, classifier, ",
            "FROM StatusEventCode",
            "WHERE active = true AND eventCode = #{eventCode}"})
    @ResultMap("StatusEventCodeResult")
    List<StatusEventCode> selectByEventCode(String eventCode);

}
