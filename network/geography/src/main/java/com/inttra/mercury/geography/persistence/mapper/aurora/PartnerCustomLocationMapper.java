package com.inttra.mercury.geography.persistence.mapper.aurora;

import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocationRequest;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Many;
import org.apache.ibatis.annotations.One;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface PartnerCustomLocationMapper {

    @Insert("INSERT INTO `PartnerCustomLocation` (`Id`, `inttraCompanyId`, `customLocationId`, " +
            "`statusCode`, `createdBy`, `lastModifiedBy`, `createdDate`, `lastModifiedDate`) " +
            "VALUES (null, #{inttraCompanyId, jdbcType=VARCHAR, typeHandler=org.apache.ibatis.type.StringTypeHandler}, #{customLocationId, jdbcType=INTEGER, typeHandler=org.apache.ibatis.type.IntegerTypeHandler}, " +
            "'Active', #{user, jdbcType=VARCHAR, typeHandler=org.apache.ibatis.type.StringTypeHandler}, #{user, jdbcType=VARCHAR, typeHandler=org.apache.ibatis.type.StringTypeHandler}, " +
            "NOW(), NOW());")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PartnerCustomLocationRequest partnerCustomLocation);

    @Select("SELECT `Id`, `inttraCompanyId`, `customLocationId`, `statusCode`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy` " +
            "FROM `PartnerCustomLocation` where Id = #{id}")
    @Results(id = "PartnerCustomLocationResult", value = {
            @Result(column = "Id", property = "id", id = true),
            @Result(column = "inttraCompanyId", property = "inttraCompanyId"),
            @Result(property = "customLocations", column = "customLocationId", javaType= List.class,
                    many = @Many(select = "getCustomLocation")),
            @Result(column = "statusCode", property = "status"),
            @Result(column = "createdDate", property = "createdDateUtc"),
            @Result(column = "createdBy", property = "createdBy"),
            @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
    })
    PartnerCustomLocation selectById(int id);

    @Select("SELECT `Id`, `unlocCode`, `countryReferenceId`, `subdivisionReferenceId`, `standardName`, `statusCode`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy` " +
            "FROM `CustomLocation` where Id = #{customLocationId}")
    List<CustomLocation> getCustomLocation(int customLocationId);

    @Update("UPDATE `PartnerCustomLocation` SET `inttraCompanyId` = #{inttraCompanyId}, `customLocationId` = #{customLocationId}, " +
            "`lastModifiedDate` = NOW(), `lastModifiedBy` = #{user} WHERE `Id` = #{id}")
    int update(PartnerCustomLocationRequest partnerCustomLocationRequest);

    @Update("UPDATE `PartnerCustomLocation` SET  " +
            "`statusCode`='Inactive', `lastModifiedDate` = NOW(), `lastModifiedBy` = #{user} WHERE `Id` = #{id}")
    int delete(PartnerCustomLocationRequest partnerCustomLocationRequest);


    @Results(id = "CustomLocationResult", value = {
            @Result(column = "Id", property = "id", id = true),
            @Result(column = "unlocCode", property = "unlocCode"),
            @Result(column = "countryReferenceId", property = "countryReference"),
            @Result(column = "subdivisionReferenceId", property = "subdivisionReference"),
            @Result(column = "standardName", property = "standardName"),
            @Result(column = "statusCode", property = "status"),
            @Result(column = "createdDate", property = "createdDateUtc"),
            @Result(column = "createdBy", property = "createdBy"),
            @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
    })
    @SelectProvider(type = CustomLocationSQLBuilder.class, method = "buildPartnerCustomLocationSearchQuery")
    List<CustomLocation> selectPartnerCustomLocationMapping(@Param("inttraCompanyId") String inttraCompanyId, @Param("unloCode")String unloCode);

    @Select("SELECT `Id`, `unloCode`, `countryReferenceId`, `subdivisionReferenceId`, `standardName`, `statusCode`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy` " +
            "FROM `CustomLocation` where Id = #{id}")
    CustomLocation getCustomLocationIdentifier(String id);

}
