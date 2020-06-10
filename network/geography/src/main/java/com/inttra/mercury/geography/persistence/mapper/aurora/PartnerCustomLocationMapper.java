package com.inttra.mercury.geography.persistence.mapper.aurora;

import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocationRequest;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Many;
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
            "VALUES (null, #{partnerCustomLocation.inttraCompanyId, jdbcType=VARCHAR, typeHandler=org.apache.ibatis.type.StringTypeHandler}, #{partnerCustomLocation.customLocationId, jdbcType=INTEGER, typeHandler=org.apache.ibatis.type.IntegerTypeHandler}, " +
            "'Active', #{createdBy, jdbcType=VARCHAR, typeHandler=org.apache.ibatis.type.StringTypeHandler}, #{createdBy, jdbcType=VARCHAR, typeHandler=org.apache.ibatis.type.StringTypeHandler}, " +
            "NOW(), NOW());")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(@Param("partnerCustomLocation") PartnerCustomLocationRequest partnerCustomLocation, @Param("createdBy") String createdBy);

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

    @Update("UPDATE `PartnerCustomLocation` SET `inttraCompanyId` = #{partnerCustomLocation.inttraCompanyId}, `customLocationId` = #{partnerCustomLocation.customLocationId}, " +
            "`lastModifiedDate` = NOW(), `lastModifiedBy` = #{lastModifiedBy} WHERE `Id` = #{partnerCustomLocation.id}")
    int update(@Param("partnerCustomLocation") PartnerCustomLocationRequest partnerCustomLocation, @Param("lastModifiedBy") String lastModifiedBy);

    @Update("UPDATE `PartnerCustomLocation` SET  " +
            "`statusCode`='Inactive', `lastModifiedDate` = NOW(), `lastModifiedBy` = #{deletedBy} WHERE `Id` = #{id}")
    int delete(@Param("id") int id, @Param("deletedBy") String deletedBy );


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
    @Select("SELECT cl.`Id` as Id, cl.`unlocCode` as unlocCode, cl.`countryReferenceId` as countryReferenceId, " +
            "cl.`subdivisionReferenceId` as subdivisionReferenceId, cl.`standardName` as standardName, " +
            "cl.`statusCode` as statusCode, cl.`createdDate` as createdDate, cl.`createdBy` as createdBy, " +
            "cl.`lastModifiedDate` as lastModifiedDate, cl.`lastModifiedBy` as lastModifiedBy " +
            "FROM CustomLocation cl, PartnerCustomLocation pcl " +
            "WHERE cl.statusCode='Active' AND pcl.customLocationId=cl.Id AND pcl.inttraCompanyId=#{inttraCompanyId}")
    List<CustomLocation> getAllCustomLocationsByInttraCompanyId(String inttraCompanyId);

    @Select("SELECT cl.`Id` as Id, cl.`unlocCode` as unlocCode, cl.`countryReferenceId` as countryReferenceId, " +
            "cl.`subdivisionReferenceId` as subdivisionReferenceId, cl.`standardName` as standardName, " +
            "cl.`statusCode` as statusCode, cl.`createdDate` as createdDate, cl.`createdBy` as createdBy, " +
            "cl.`lastModifiedDate` as lastModifiedDate, cl.`lastModifiedBy` as lastModifiedBy " +
            "FROM CustomLocation cl, PartnerCustomLocation pcl " +
            "WHERE cl.statusCode='Active' AND pcl.customLocationId=cl.Id AND pcl.inttraCompanyId=#{partnerCompanyId} AND cl.unlocCode =#{unlocCode}")
    CustomLocation getCustomLocation(@Param("inttraCompanyId") String inttraCompanyId, @Param("unlocCode") String unlocCode);

}
