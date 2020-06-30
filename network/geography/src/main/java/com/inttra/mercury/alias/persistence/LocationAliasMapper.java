package com.inttra.mercury.alias.persistence;

import com.inttra.mercury.alias.model.LocationAlias;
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

public interface LocationAliasMapper {

    String TABLE_NAME = "LocationAlias";

    @Results(id = "AliasResult", value = {
            @Result(column = "id", property = "id", id = true),
            @Result(column = "ownerId", property = "ownerId"),
            @Result(column = "refId", property = "refId"),
            @Result(column = "prime", property = "prime", javaType = Boolean.class),
            @Result(column = "active", property = "active", javaType = Boolean.class),
            @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
            @Result(column = "defaultLocation", property = "defaultLocation", javaType = Boolean.class),
            @Result(column = "locationName", property = "locationName"),
    })
    @Select({"SELECT id, ownerType, ownerId, alias, refId, prime, active, lastModifiedDate, lastModifiedBy, defaultLocation, locationName " +
            "FROM " + TABLE_NAME +
            " WHERE " +
            "ownerType = #{ownerType} AND " +
            "ownerId = #{ownerId} AND " +
            "alias = #{alias}",
            "ORDER BY defaultLocation DESC LIMIT 2"})
    List<LocationAlias> findByAliasName(@Param("ownerType") OwnerEntityType ownerType, @Param("ownerId") int ownerId, @Param("alias") String alias);

    @ResultMap("AliasResult")
    @Select({"SELECT id, ownerType, ownerId, alias, refId, prime, active, lastModifiedDate, lastModifiedBy, defaultLocation, locationName " +
            "FROM " + TABLE_NAME +
            " WHERE " +
            "ownerType = #{ownerType} AND " +
            "ownerId  = #{ownerId} AND " +
            "refId = #{refId} ",
            "ORDER BY prime DESC LIMIT 1"})
    LocationAlias findByReferencedId(@Param("ownerType") OwnerEntityType ownerType, @Param("ownerId") int ownerId, @Param("refId") int refId);

    @ResultMap("AliasResult")
    @Select({"SELECT id, ownerType, ownerId, alias, refId, prime, ",
            "active, lastModifiedDate, lastModifiedBy, defaultLocation, locationName ",
            "FROM " + TABLE_NAME + " WHERE id = #{id}"})
    LocationAlias getAliasById(@Param("id") int id);

    @Insert({"INSERT INTO " + TABLE_NAME + " (id, ownerType, ownerId, alias, refId, prime, active, lastModifiedDate, lastModifiedBy, defaultLocation, locationName) ",
            "VALUES (#{id}, #{ownerType}, #{ownerId}, #{alias}, #{refId}, #{prime}, #{active}, NOW(), #{lastModifiedBy}, #{defaultLocation}, #{locationName})"})
    @Options(useGeneratedKeys = true)
    int create(LocationAlias alias);

    @Update({"UPDATE " + TABLE_NAME + " SET alias = #{alias}, prime = #{prime}, active = #{active}, ",
            "lastModifiedDate = NOW(), lastModifiedBy = #{lastModifiedBy},  defaultLocation = #{defaultLocation},  locationName = #{locationName}",
            "WHERE id = #{id}"})
    int update(LocationAlias alias);

    @Delete("DELETE FROM " + TABLE_NAME + " WHERE Id = #{id}")
    int delete(int id);
}
