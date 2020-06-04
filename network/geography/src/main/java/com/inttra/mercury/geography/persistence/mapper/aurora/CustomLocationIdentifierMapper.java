package com.inttra.mercury.geography.persistence.mapper.aurora;

import com.inttra.mercury.geography.model.CustomLocationIdentifier;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.annotations.Update;

public interface CustomLocationIdentifierMapper {

    @Insert("INSERT INTO `CustomLocationIdentifier` (`Id`, `unloCode`, `countryReferenceId`, `subdivisionReferenceId`, `standardName`, " +
            "`statusCode`, `createdBy`, `lastModifiedBy`, `createdDate`, `lastModifiedDate`) " +
            "VALUES (null, #{unloCode, jdbcType=VARCHAR, typeHandler=org.apache.ibatis.type.StringTypeHandler}, #{countryReference, jdbcType=INTEGER, typeHandler=org.apache.ibatis.type.IntegerTypeHandler}, #{subdivisionReference, jdbcType=INTEGER, typeHandler=org.apache.ibatis.type.IntegerTypeHandler}, #{standardName, jdbcType=VARCHAR, typeHandler=org.apache.ibatis.type.StringTypeHandler}, #{status, jdbcType=VARCHAR, typeHandler=org.apache.ibatis.type.StringTypeHandler}, " +
            "#{createdBy, jdbcType=VARCHAR, typeHandler=org.apache.ibatis.type.StringTypeHandler}, #{lastModifiedBy, jdbcType=VARCHAR, typeHandler=org.apache.ibatis.type.StringTypeHandler}, NOW(), NOW());")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(CustomLocationIdentifier customLocationIdentifier);

    @Select("SELECT `Id`, `unloCode`, `countryReferenceId`, `subdivisionReferenceId`, `standardName`, `statusCode`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy` " +
            "FROM `CustomLocationIdentifier` where Id = #{id}")
    @Results(id = "CustomLocationResult", value = {
            @Result(column = "Id", property = "id", id = true),
            @Result(column = "unloCode", property = "unloCode"),
            @Result(column = "countryReferenceId", property = "countryReference"),
            @Result(column = "subdivisionReferenceId", property = "subdivisionReference"),
            @Result(column = "standardName", property = "standardName"),
            @Result(column = "statusCode", property = "status"),
            @Result(column = "createdDate", property = "createdDateUtc"),
            @Result(column = "createdBy", property = "createdBy"),
            @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
    })
    CustomLocationIdentifier selectById(int id);

    @Update("UPDATE `CustomLocationIdentifier` SET `unloCode` = #{unloCode}, `countryReferenceId` = #{countryReference}, `subdivisionReferenceId` = #{subdivisionReference}, `standardName` = #{standardName}, " +
            "`statusCode` = #{status}, `lastModifiedDate` = NOW(), `lastModifiedBy` = #{lastModifiedBy} WHERE `Id` = #{id}")
    int update(CustomLocationIdentifier customLocationIdentifier);

    @Delete("DELETE FROM `CustomLocationIdentifier` " +
            "WHERE Id = #{id}")
    int delete(int id);

    @SelectProvider(type = CustomLocationSQLBuilder.class, method = "buildCustomLocationSearchQuery")
    @ResultMap("CustomLocationResult")
    CustomLocationIdentifier select(CustomLocationIdentifier customLocationIdentifier);

}
