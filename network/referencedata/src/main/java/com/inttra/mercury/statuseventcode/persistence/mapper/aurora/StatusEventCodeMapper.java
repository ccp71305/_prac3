package com.inttra.mercury.statuseventcode.persistence.mapper.aurora;

import com.inttra.mercury.statuseventcode.model.StatusEventCode;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.SelectProvider;

import java.util.List;

public interface StatusEventCodeMapper {

    @SelectProvider(type = StatusEventCodeSQLBuilder.class, method = "buildStatusEventCodeSearchQuery")
    @Results(id="statusEventCodeResult", value = {
            @Result(column = "eventCode", property = "eventCode", id = true),
            @Result(column = "description", property = "description"),
            @Result(column = "classifier", property = "classifier"),
            @Result(column = "active", property = "active", javaType = java.lang.Boolean.class),
            @Result(column = "createdDateUtc", property = "createdDateUtc"),
            @Result(column = "createdBy", property = "createdBy"),
            @Result(column = "lastModifiedDateUtc", property = "lastModifiedDateUtc"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy")
    })
    List<StatusEventCode> selectStatusEventCode(StatusEventCode statusEventCode);

}
