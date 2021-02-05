package com.inttra.mercury.globalcompany.persistence;

import com.inttra.mercury.globalcompany.model.GlobalCompany;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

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
            "id = #{id}"})
    GlobalCompany findById(@Param("id") int id);


    @Insert({"INSERT INTO " + TABLE_NAME + " (id, globalCompanyName, lastModifiedDate, lastModifiedBy) " +
            "VALUES (#{id}, #{globalCompanyName}, NOW(), #{lastModifiedBy})"})
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int create(GlobalCompany globalCompany);


    @Update({"UPDATE " + TABLE_NAME + " SET globalCompanyName = #{globalCompanyName}, lastModifiedDate = NOW(), " +
            "lastModifiedBy = #{lastModifiedBy} " +
            "WHERE id = #{id}"})
    int update(GlobalCompany changedGlobalCompany);


    @Delete("DELETE FROM " + TABLE_NAME + " WHERE Id = #{id}")
    int delete(int id);

}
