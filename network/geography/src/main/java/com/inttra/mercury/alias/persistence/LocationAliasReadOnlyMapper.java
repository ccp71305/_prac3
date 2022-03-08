package com.inttra.mercury.alias.persistence;

import com.inttra.mercury.alias.model.LocationAlias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface LocationAliasReadOnlyMapper {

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
            "refId = #{refId} AND " +
            "active = true " +
            "ORDER BY prime DESC LIMIT 1"})
    LocationAlias findByReferencedId(@Param("ownerType") OwnerEntityType ownerType, @Param("ownerId") int ownerId, @Param("refId") int refId);

    @Select({"SELECT id, ownerType, ownerId, alias, refId, prime, active, lastModifiedDate, lastModifiedBy, defaultLocation, locationName " +
            "FROM " + TABLE_NAME +
            " WHERE " +
            "id = #{aliasId} "})
    LocationAlias findByAliasId(int aliasId);


    @Select({"SELECT a.id as id, a.ownerType as ownerType, a.ownerId as ownerId, a.alias as alias, a.refId as refId, a.prime as prime, a.active as active, " +
         "a.lastModifiedDate as lastModifiedDate, a.lastModifiedBy as lastModifiedBy, a.defaultLocation as defaultLocation , p.standardName as locationName," +
            " a.locationName as description" +
            " FROM " + TABLE_NAME + " a" +
            " INNER JOIN Location p" +
            " ON p.Id = a.refId" +
            " WHERE " +
            "ownerId = #{ownerId} AND " +
            "active = true"})
    List<LocationAlias> findByOwnerId(@Param("ownerId") int ownerId);

    @ResultMap("AliasResult")
    @Select({"SELECT id, ownerType, ownerId, alias, refId, prime, ",
            "active, lastModifiedDate, lastModifiedBy, defaultLocation, locationName ",
            "FROM " + TABLE_NAME + " WHERE id = #{id}"})
    LocationAlias getAliasById(@Param("id") int id);

    @ResultMap("AliasResult")
    @Select({"SELECT id, ownerType, ownerId, alias, refId, prime, active, lastModifiedDate, lastModifiedBy, defaultLocation, locationName " +
            "FROM " + TABLE_NAME +
            " WHERE " +
            "ownerType = #{ownerType} AND " +
            "ownerId  = #{ownerId} AND " +
            "refId = #{refId} AND ",
            "alias = #{alias} AND active = true"})
    List<LocationAlias> findIfAliasExists(@Param("ownerType") OwnerEntityType ownerType, @Param("ownerId") int ownerId,
                                    @Param("refId") int refId, @Param("alias") String alias);

    @Select({"SELECT inttraCompanyId FROM NetworkParticipant where Id = #{id}"})
    Long getInttraCompanyId(@Param("id") int id);
}
