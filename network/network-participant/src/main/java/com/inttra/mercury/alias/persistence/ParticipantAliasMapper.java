package com.inttra.mercury.alias.persistence;

import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface ParticipantAliasMapper {

    String TABLE_NAME = "ParticipantAlias";

    @Results(id = "AliasResult", value = {
            @Result(column = "id", property = "id", id = true),
            @Result(column = "ownerId", property = "ownerId"),
            @Result(column = "refId", property = "refId"),
            @Result(column = "prime", property = "prime", javaType = Boolean.class),
            @Result(column = "active", property = "active", javaType = Boolean.class),
            @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
            @Result(column = "defaultCompanyPreference", property = "defaultCompanyPreference", javaType = Boolean.class),

    })
    @Select({"SELECT id, ownerType, ownerId, alias, refId, prime, active, lastModifiedDate, lastModifiedBy, IFNULL(defaultCompanyPreference, 0) " +
            "FROM " + TABLE_NAME +
            " WHERE " +
            "ownerType = #{ownerType} AND " +
            "ownerId = #{ownerId} AND " +
            "active = true AND " +
            "alias = #{alias}"})
    List<Alias> findByAliasName(@Param("ownerType") OwnerEntityType ownerType, @Param("ownerId") int ownerId, @Param("alias") String alias);

    @ResultMap("AliasResult")
    @Select({"SELECT id, ownerType, ownerId, alias, refId, prime, active, lastModifiedDate, lastModifiedBy, IFNULL(defaultCompanyPreference, 0) " +
            "FROM " + TABLE_NAME +
            " WHERE " +
            "ownerType = #{ownerType} AND " +
            "ownerId  = #{ownerId} AND " +
            "active = true AND " +
            "refId = #{refId}",
            "ORDER BY prime DESC LIMIT 1"})
    Alias findByReferencedId(@Param("ownerType") OwnerEntityType ownerType, @Param("ownerId") int ownerId, @Param("refId") int refId);

    @ResultMap("AliasResult")
    @Select({"SELECT id, ownerType, ownerId, alias, refId, prime, ",
            "active, lastModifiedDate, lastModifiedBy, IFNULL(defaultCompanyPreference, 0)",
            "FROM " + TABLE_NAME + " WHERE id = #{id}"})
    Alias getAliasById(@Param("id") int id);

    @Insert({"INSERT INTO " + TABLE_NAME + " (id, ownerType, ownerId, alias, refId, prime, active, lastModifiedDate, lastModifiedBy, defaultCompanyPreference) ",
            "VALUES (#{id}, #{ownerType}, #{ownerId}, #{alias}, #{refId}, #{prime}, #{active}, NOW(), #{lastModifiedBy}, #{defaultCompanyPreference})"})
    @Options(useGeneratedKeys = true)
    int create(Alias alias);

    @Update({"UPDATE " + TABLE_NAME + " SET alias = #{alias}, prime = #{prime}, active = #{active}, ",
            "lastModifiedDate = NOW(), lastModifiedBy = #{lastModifiedBy}, defaultCompanyPreference = #{defaultCompanyPreference}",
            "WHERE id = #{id}"})
    int update(Alias alias);

    @Delete("DELETE FROM " + TABLE_NAME + " WHERE Id = #{id}")
    int delete(int id);
}
