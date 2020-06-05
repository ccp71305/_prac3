package com.inttra.mercury.geography.persistence.mapper.aurora;

import com.inttra.mercury.geography.model.CustomLocationIdentifier;
import com.inttra.mercury.geography.model.PartnerCustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocationMapping;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.One;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface PartnerCustomLocationMapper {

    @Insert("INSERT INTO `PartnerCustomLocation` (`Id`, `inttraCompanyId`, `customLocationIdentifierId`, " +
            "`statusCode`, `createdBy`, `lastModifiedBy`, `createdDate`, `lastModifiedDate`) " +
            "VALUES (null, #{inttraCompanyId, jdbcType=VARCHAR, typeHandler=org.apache.ibatis.type.StringTypeHandler}, #{customLocationIdentifierId, jdbcType=INTEGER, typeHandler=org.apache.ibatis.type.IntegerTypeHandler}, " +
            "#{status, jdbcType=VARCHAR, typeHandler=org.apache.ibatis.type.StringTypeHandler}, " +
            "#{createdBy, jdbcType=VARCHAR, typeHandler=org.apache.ibatis.type.StringTypeHandler}, #{lastModifiedBy, jdbcType=VARCHAR, typeHandler=org.apache.ibatis.type.StringTypeHandler}, NOW(), NOW());")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PartnerCustomLocation partnerCustomLocation);

    @Select("SELECT `Id`, `inttraCompanyId`, `customLocationIdentifierId`, `statusCode`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy` " +
            "FROM `PartnerCustomLocation` where Id = #{id}")
    @Results(id = "PartnerCustomLocationResult", value = {
            @Result(column = "Id", property = "id", id = true),
            @Result(column = "inttraCompanyId", property = "inttraCompanyId"),
            @Result(column = "customLocationIdentifierId", property = "customLocationIdentifierId"),
            @Result(column = "statusCode", property = "status"),
            @Result(column = "createdDate", property = "createdDateUtc"),
            @Result(column = "createdBy", property = "createdBy"),
            @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
    })
    PartnerCustomLocation selectById(int id);

    @Update("UPDATE `PartnerCustomLocation` SET `inttraCompanyId` = #{inttraCompanyId}, `customLocationIdentifierId` = #{customLocationIdentifierId}, " +
            "`statusCode` = #{status}, " +
            "`lastModifiedDate` = NOW(), `lastModifiedBy` = #{lastModifiedBy} WHERE `Id` = #{id}")
    int update(PartnerCustomLocation partnerCustomLocation);

    @Delete("DELETE FROM `PartnerCustomLocation` " +
            "WHERE Id = #{id}")
    int delete(int id);

    @Select("SELECT pc.`Id` as Id, \n" +
            "pc.`inttraCompanyId` as inttraCompanyId, \n" +
            "pc.`customLocationIdentifierId` as customLocationIdentifierId, \n" +
            "pc.`statusCode` as statusCode, \n" +
            "pc.`createdDate` as createdDate, pc.`createdBy` as createdBy, pc.`lastModifiedDate` as lastModifiedDate, pc.`lastModifiedBy` as lastModifiedBy  FROM PartnerCustomLocation pc, CustomLocationIdentifier cli " +
            "WHERE pc.inttraCompanyId=#{inttraCompanyId} and cli.unloCode=#{unloCode} and  pc.customLocationIdentifierId=cli.Id")
    @Results(id = "PartnerCustomLocationMappingResult", value = {
            @Result(column = "Id", property = "id", id = true),
            @Result(column = "inttraCompanyId", property = "inttraCompanyId"),
            @Result(column = "customLocationIdentifierId", property = "customLocationIdentifierId"),
            @Result(property = "customLocationIdentifier", column = "customLocationIdentifierId", javaType = CustomLocationIdentifier.class,
                    one = @One(select = "getCustomLocationIdentifier")),
            @Result(column = "statusCode", property = "status"),
            @Result(column = "createdDate", property = "createdDateUtc"),
            @Result(column = "createdBy", property = "createdBy"),
            @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
    })
    PartnerCustomLocationMapping selectPartnerCustomLocationMapping(@Param("inttraCompanyId") String inttraCompanyId, @Param("unloCode")String unloCode);

    @Select("SELECT `Id`, `unloCode`, `countryReferenceId`, `subdivisionReferenceId`, `standardName`, `statusCode`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy` " +
            "FROM `CustomLocationIdentifier` where Id = #{id}")
    CustomLocationIdentifier getCustomLocationIdentifier(String id);

}
