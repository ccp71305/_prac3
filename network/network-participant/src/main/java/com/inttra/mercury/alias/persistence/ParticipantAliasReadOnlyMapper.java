package com.inttra.mercury.alias.persistence;

import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface ParticipantAliasReadOnlyMapper {

    String TABLE_NAME = "ParticipantAlias";

    @Results(id = "AliasResult", value = {
            @Result(column = "id", property = "id", id = true),
            @Result(column = "ownerId", property = "ownerId"),
            @Result(column = "refId", property = "refId"),
            @Result(column = "prime", property = "prime", javaType = Boolean.class),
            @Result(column = "active", property = "active", javaType = Boolean.class),
            @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
            @Result(column = "defaultCompany", property = "defaultCompany", javaType = Boolean.class),

    })
    @Select({"SELECT id, ownerType, ownerId, alias, refId, prime, active, lastModifiedDate, lastModifiedBy, IFNULL(defaultCompany, 0) defaultCompany " +
            "FROM " + TABLE_NAME +
            " WHERE " +
            "ownerType = #{ownerType} AND " +
            "ownerId = #{ownerId} AND " +
            "active = true AND " +
            "alias = #{alias}"})
    List<Alias> findByAliasName(@Param("ownerType") OwnerEntityType ownerType, @Param("ownerId") int ownerId, @Param("alias") String alias);

    @ResultMap("AliasResult")
    @Select({"SELECT id, ownerType, ownerId, alias, refId, prime, active, lastModifiedDate, lastModifiedBy, IFNULL(defaultCompany, 0) defaultCompany " +
            "FROM " + TABLE_NAME +
            " WHERE " +
            "ownerType = #{ownerType} AND " +
            "ownerId  = #{ownerId} AND " +
            "active = true AND " +
            "refId = #{refId}",
            "ORDER BY prime DESC LIMIT 1"})
    Alias findByReferencedId(@Param("ownerType") OwnerEntityType ownerType, @Param("ownerId") int ownerId, @Param("refId") int refId);

    @Select({"SELECT id, ownerType, ownerId, alias, refId, prime, active, lastModifiedDate, lastModifiedBy, IFNULL(defaultCompany, 0) defaultCompany " +
            "FROM " + TABLE_NAME +
            " WHERE " +
            "active = true AND " +
            "id = #{aliasId}"})
    Alias findByAliasId(int aliasId);

    @Select({"SELECT a.id as id, a.ownerType as ownerType, a.ownerId as ownerId, a.alias as alias, a.refId as refId, p.name as refName, a.prime as prime, " +
            "a.active as active, a.lastModifiedDate as lastModifiedDate, a.lastModifiedBy as lastModifiedBy, IFNULL(a.defaultCompany, 0) as defaultCompany, " +
            "p.inttraCompanyId as refInttraCompanyId" +
            " FROM " + TABLE_NAME + " a" +
            " INNER JOIN NetworkParticipant p" +
            " ON p.Id = a.refId" +
            " WHERE " +
            "ownerId = #{ownerId} AND " +
            "active = true"})
    List<Alias> findByOwnerId(@Param("ownerId") int ownerId);

    @ResultMap("AliasResult")
    @Select({"SELECT id, ownerType, ownerId, alias, refId, prime, active, lastModifiedDate, lastModifiedBy, IFNULL(defaultCompany, 0) defaultCompany " +
            "FROM " + TABLE_NAME +
            " WHERE " +
            "ownerType = #{ownerType} AND " +
            "ownerId  = #{ownerId} AND " +
            "active = true AND " +
            "refId = #{refId} AND " +
            "alias = #{alias}"})
    List<Alias> findIfAliasExists(@Param("ownerType") OwnerEntityType ownerType, @Param("ownerId") int ownerId,
                            @Param("refId") int refId, @Param("alias") String alias);

}
