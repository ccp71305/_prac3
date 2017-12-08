package com.inttra.mercury.aliases.persistence.mapper;

import com.inttra.mercury.aliases.model.Alias;
import com.inttra.mercury.aliases.model.OwnerEntityType;
import com.inttra.mercury.aliases.model.ReferencedEntityType;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Deprecated
public interface AliasesMapper {
    @Results(id = "AliasResult", value = {
            @Result(column = "id", property = "id", id = true),
            @Result(column = "ownerType", property = "ownerType", javaType = OwnerEntityType.class),
            @Result(column = "ownerId", property = "ownerId"),
            @Result(column = "refType", property = "refType", javaType = ReferencedEntityType.class),
            @Result(column = "refId", property = "refId"),
            @Result(column = "prime", property = "prime", javaType = Boolean.class),
            @Result(column = "active", property = "active", javaType = Boolean.class),
            @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
    })
    @Select({"SELECT id, ownerType, ownerId, alias, refType, refId, prime,",
                "active, lastModifiedDate, lastModifiedBy",
            "FROM Alias",
            "WHERE ownerType = #{ownerType} AND ownerId = #{ownerId}",
                "AND alias = #{alias} AND refType = #{refType}"})
    Alias getAlias(@Param("ownerType") OwnerEntityType ownerType, @Param("ownerId") int ownerId,
                   @Param("alias") String alias, @Param("refType") ReferencedEntityType refType);

    @ResultMap("AliasResult")
    @Select({"SELECT id, ownerType, ownerId, alias, refType, refId, prime,",
                "active, lastModifiedDate, lastModifiedBy",
            "FROM Alias",
            "WHERE ownerType = #{ownerType} AND ownerId  = #{ownerId} AND refType = #{refType} AND refId = #{refId}",
            "ORDER BY prime DESC LIMIT 1"})
    Alias queryPrimaryAliasBetween(@Param("ownerType") OwnerEntityType ownerType, @Param("ownerId") int ownerId,
                                   @Param("refType") ReferencedEntityType refType, @Param("refId") int refId);

    @ResultMap("AliasResult")
    @Select({"SELECT id, ownerType, ownerId, alias, refType, refId, prime,",
            "active, lastModifiedDate, lastModifiedBy",
            "FROM Alias WHERE id = #{id}"})
    Alias getAliasById(@Param("id") int id);

    @Insert({"INSERT INTO Alias (id, ownerType, ownerId, alias, refType, refId, prime, active, lastModifiedDate, lastModifiedBy)",
            "VALUES (#{id}, #{ownerType}, #{ownerId}, #{alias}, #{refType}, #{refId}, #{prime}, #{active}, NOW(), #{lastModifiedBy})"})
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Alias alias);

    @Update({"UPDATE Alias SET alias = #{alias}, prime = #{prime}, active = #{active},",
                "lastModifiedDate = NOW(), lastModifiedBy = #{lastModifiedBy}",
            "WHERE id = #{id}"})
    int update(Alias alias);

    @Delete("DELETE FROM Alias WHERE Id = #{id}")
    int delete(int id);
}
