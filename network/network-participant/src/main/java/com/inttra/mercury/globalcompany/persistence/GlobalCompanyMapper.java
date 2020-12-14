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

    @Select({"SELECT g.id as id, g.globalCompanyName as globalCompanyName, g.lastModifiedDate as lastModifiedDate," +
            " g.lastModifiedBy as lastModifiedBy, n.name as companyName, n.Id as companyId," +
            " CONCAT( a.street1, a.street2, a.street3 ) as address, a.city as city, a.country as country" +
            " FROM " + TABLE_NAME + " g" +
            " LEFT JOIN NetworkParticipant n ON n.globalId = g.id" +
            " INNER JOIN Address a ON a.NetworkParticipantId = n.id" +
            " WHERE " +
            "g.globalCompanyName LIKE #{name} OR " +
            "g.id = #{id}" })
    List<GlobalCompany> find(@Param("id") int id, @Param("name") String name);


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
