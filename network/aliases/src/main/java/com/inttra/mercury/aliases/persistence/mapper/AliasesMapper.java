package com.inttra.mercury.aliases.persistence.mapper;

import com.inttra.mercury.aliases.model.Alias;
import com.inttra.mercury.aliases.model.OwnerEntityType;
import com.inttra.mercury.aliases.model.ReferencedEntityType;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

public interface AliasesMapper {
    @Results(id="AliasResult", value = {
            @Result(column = "id", property = "id", id = true),
            @Result(column = "ownerType", property = "ownerType", javaType = OwnerEntityType.class),
            @Result(column = "ownerId", property = "ownerId"),
            @Result(column = "refType", property = "refType", javaType = ReferencedEntityType.class),
            @Result(column = "refId", property = "refId"),
            @Result(column = "primary", property = "primary", javaType = Boolean.class),
            @Result(column = "active", property = "active", javaType = Boolean.class),
            @Result(column = "createdDate", property = "createdDateUtc"),
            @Result(column = "createdBy", property = "createdBy"),
            @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
    })
    @Select({"SELECT `id`, `ownerType`, `ownerId`, `alias`, `refType`, `refId`, `primary`,",
                "`active`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`",
            "FROM `aliases`",
            "WHERE `ownerType` = #{ownerType} AND `ownerId` = #{ownerId}",
                "AND `alias` = #{alias} AND `refType` = #{refType}"})
    Alias getAlias(@Param("ownerType") OwnerEntityType ownerType, @Param("ownerId") int ownerId,
                   @Param("alias") String alias, @Param("refType") ReferencedEntityType refType);

    @ResultMap("AliasResult")
    @Select({"SELECT `id`, `ownerType`, `ownerId`, `alias`, `refType`, `refId`, `primary`,",
                "`active`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`",
            "FROM `aliases`",
            "WHERE `ownerType` = #{ownerType} AND `ownerId`  = #{ownerId} AND `refType` = #{refType} AND `refId` = #{refId}",
            "ORDER BY `primary` DESC LIMIT 1"})
    Alias queryPrimaryAliasBetween(@Param("ownerType") OwnerEntityType ownerType, @Param("ownerId") int ownerId,
                                   @Param("refType") ReferencedEntityType refType, @Param("refId") int refId);
}
