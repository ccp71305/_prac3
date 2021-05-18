package com.inttra.mercury.statuseventcode.persistence.mapper.aurora;

import com.inttra.mercury.statuseventcode.model.StatusEventCode;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;

import java.util.List;

public interface StatusEventCodeMapper {

    @Select({"SELECT eventCode, description, classifier, active, ",
            "createdDateUtc, createdBy, lastModifiedDateUtc, lastModifiedBy",
            "FROM StatusEventCode"})
    @Results(id="statusEventCodeResult", value = {
            @Result(column = "eventCode", property = "eventCode", id = true),
            @Result(column = "description", property = "description"),
            @Result(column = "classifier", property = "classifier"),
            @Result(column = "active", property = "active"),
            @Result(column = "createdDate", property = "createdDateUtc"),
            @Result(column = "createdBy", property = "createdBy"),
            @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy")
    })
    List<StatusEventCode> selectAll();

    @SelectProvider(type = StatusEventCodeSQLBuilder.class, method = "buildStatusEventCodeSearchQuery")
    @ResultMap("statusEventCodeResult")
    List<StatusEventCode> selectStatusEventCode(StatusEventCode statusEventCode);

}
