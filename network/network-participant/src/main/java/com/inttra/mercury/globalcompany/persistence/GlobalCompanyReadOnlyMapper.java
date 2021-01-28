package com.inttra.mercury.globalcompany.persistence;

import com.inttra.mercury.globalcompany.model.GlobalCompany;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface GlobalCompanyReadOnlyMapper {

    String TABLE_NAME = "GlobalCompany";

    @Results(id = "GlobalCompany", value = {
            @Result(column = "id", property = "id", id = true),
            @Result(column = "globalCompanyName", property = "globalCompanyName"),
            @Result(column = "lastModifiedDate", property = "lastModifiedDate"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy")
    })

    @Select({"SELECT id, globalCompanyName, lastModifiedDate, lastModifiedBy" +
            " FROM " + TABLE_NAME +
            " WHERE " +
            "globalCompanyName RLIKE #{name} " })
    List<GlobalCompany> search(@Param("name") String name);

}
