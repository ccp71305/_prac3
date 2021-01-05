package com.inttra.mercury.globalcompany.persistence;

import com.inttra.mercury.globalcompany.model.GlobalCompany;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface GlobalCompanyMapper {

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


    @Select({"SELECT id, globalCompanyName, lastModifiedDate, lastModifiedBy" +
            " FROM " + TABLE_NAME +
            " WHERE " +
            "id = #{id}"})
    GlobalCompany findById(@Param("id") int id);


    @Insert({"INSERT INTO " + TABLE_NAME + " (id, globalCompanyName, lastModifiedDate, lastModifiedBy) " +
            "VALUES (#{id}, #{globalCompanyName}, NOW(), #{lastModifiedBy})"})
    @Options(useGeneratedKeys = true)
    int create(GlobalCompany globalCompany);


    @Update({"UPDATE " + TABLE_NAME + " SET globalCompanyName = #{globalCompanyName}, lastModifiedDate = NOW(), " +
            "lastModifiedBy = #{lastModifiedBy} " +
            "WHERE id = #{id}"})
    int update(GlobalCompany changedGlobalCompany);


    @Delete("DELETE FROM " + TABLE_NAME + " WHERE Id = #{id}")
    int delete(int id);

}
