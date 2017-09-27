package com.inttra.mercury.alias.persistence;

import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.model.ReferencedEntityType;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface ParticipantAliasMapper {

    @Results(id = "AliasResult", value = {
            @Result(column = "id", property = "id", id = true),
            @Result(column = "ownerId", property = "ownerId"),
            @Result(column = "refType", property = "refType", javaType = ReferencedEntityType.class),
            @Result(column = "refId", property = "refId"),
            @Result(column = "prime", property = "prime", javaType = Boolean.class),
            @Result(column = "active", property = "active", javaType = Boolean.class),
            @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
    })
    @Select({"SELECT id, ownerType, ownerId, alias, refType, refId, prime, active, lastModifiedDate, lastModifiedBy " +
            "FROM Alias" +
            "WHERE " +
            "ownerType = #{ownerType} AND " +
            "ownerId = #{ownerId} AND " +
            "alias = #{alias} AND " +
            "refType = #{refType}"})
    Alias find(@Param("ownerType") OwnerEntityType ownerType, @Param("ownerId") int ownerId, @Param("alias") String alias, @Param("refType") ReferencedEntityType refType);

    @ResultMap("AliasResult")
    @Select({"SELECT id, ownerType, ownerId, alias, refType, refId, prime, active, lastModifiedDate, lastModifiedBy " +
            "FROM Alias" +
            "WHERE " +
            "ownerType = #{ownerType} AND " +
            "ownerId  = #{ownerId} AND " +
            "refType = #{refType} AND " +
            "refId = #{refId}",
            "ORDER BY prime DESC LIMIT 1"})
    Alias find(@Param("ownerType") OwnerEntityType ownerType, @Param("ownerId") int ownerId, @Param("refType") ReferencedEntityType refType, @Param("refId") int refId);

    @ResultMap("AliasResult")
    @Select({"SELECT id, ownerType, ownerId, alias, refType, refId, prime,",
            "active, lastModifiedDate, lastModifiedBy",
            "FROM Alias WHERE id = #{id}"})
    Alias getAliasById(@Param("id") int id);

    @Insert({"INSERT INTO Alias (id, ownerType, ownerId, alias, refType, refId, prime, active, lastModifiedDate, lastModifiedBy)",
            "VALUES (#{id}, #{ownerType}, #{ownerId}, #{alias}, #{refType}, #{refId}, #{prime}, #{active}, NOW(), #{lastModifiedBy})"})
    @Options(useGeneratedKeys = true)
    int create(Alias alias);

    @Update({"UPDATE Alias SET alias = #{alias}, prime = #{prime}, active = #{active},",
            "lastModifiedDate = NOW(), lastModifiedBy = #{lastModifiedBy}",
            "WHERE id = #{id}"})
    int update(Alias alias);

    @Delete("DELETE FROM Alias WHERE Id = #{id}")
    int delete(int id);
}
