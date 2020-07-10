package com.inttra.mercury.geography.persistence.mapper.aurora;

import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocationRequest;
import com.inttra.mercury.geography.model.PartnerCustomLocation;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface PartnerCustomLocationMapper {

    @Insert("INSERT INTO `PartnerCustomLocation` (`Id`, `inttraCompanyId`, `customLocationId`, " +
            "`statusCode`, `createdBy`, `lastModifiedBy`, `createdDate`, `lastModifiedDate`) " +
            "VALUES (null, #{partnerCustomLocation.inttraCompanyId, jdbcType=VARCHAR, typeHandler=org.apache.ibatis.type.StringTypeHandler}, #{partnerCustomLocation.customLocationId, jdbcType=INTEGER, typeHandler=org.apache.ibatis.type.IntegerTypeHandler}, " +
            "'Active', #{createdBy, jdbcType=VARCHAR, typeHandler=org.apache.ibatis.type.StringTypeHandler}, #{createdBy, jdbcType=VARCHAR, typeHandler=org.apache.ibatis.type.StringTypeHandler}, " +
            "NOW(), NOW());")
    @Options(useGeneratedKeys = true, keyProperty = "partnerCustomLocation.id", keyColumn = "Id")
    int insert(@Param("partnerCustomLocation") PartnerCustomLocationRequest partnerCustomLocation, @Param("createdBy") String createdBy);

    @Select("SELECT Id as id, inttraCompanyId, customLocationId, statusCode, createdDate as createdDateUTC, createdBy, lastModifiedDate as lastModifiedDateUTC, lastModifiedBy " +
            "FROM `PartnerCustomLocation` where Id = #{id}")
    PartnerCustomLocation selectById(int id);

    @Update("UPDATE `PartnerCustomLocation` SET  " +
            "`statusCode`='Inactive', `lastModifiedDate` = NOW(), `lastModifiedBy` = #{deletedBy} WHERE `Id` = #{id}")
    int delete(@Param("id") int id, @Param("deletedBy") String deletedBy );


    @Select(" SELECT cl.Id, cl.unlocCode, cl.countryReferenceId, c.standardName as countryName, cl.subdivisionReferenceId, " +
            " s.standardName as subdivisionName, cl.standardName, cl.statusCode, cl.createdDate, cl.createdBy, " +
            " cl.lastModifiedDate, cl.lastModifiedBy FROM PartnerCustomLocation pcl " +
            " LEFT JOIN CustomLocation cl on pcl.customLocationId = cl.Id " +
            " LEFT JOIN Subdivision s on cl.subdivisionReferenceId = s.Id " +
            " LEFT JOIN Country c on cl.countryReferenceId = c.Id where pcl.inttraCompanyId=#{inttraCompanyId} AND pcl.statusCode='Active' AND cl.statusCode='Active'")
    @Results(
            id = "CustomLocationResult",
            value = {
                    @Result(column = "Id", property = "id", id = true),
                    @Result(column = "unlocCode", property = "unlocCode"),
                    @Result(column = "countryReferenceId", property = "countryReference"),
                    @Result(column = "countryName", property = "countryName"),
                    @Result(column = "subdivisionReferenceId", property = "subdivisionReference"),
                    @Result(column = "subdivisionName", property = "subdivisionName"),
                    @Result(column = "standardName", property = "standardName"),
                    @Result(column = "statusCode", property = "status"),
                    @Result(column = "createdDate", property = "createdDateUtc"),
                    @Result(column = "createdBy", property = "createdBy"),
                    @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
                    @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
            })
    List<CustomLocation> getAllCustomLocationsByInttraCompanyId(String inttraCompanyId);

    @Select({"<script>", "SELECT COUNT(1) FROM PartnerCustomLocation where customLocationId = #{customLocationId} and " +
            " inttraCompanyId in ", " <foreach item='item' index='index' collection='inttraCompanyIdList' open='(' separator=',' close=')'> #{item} </foreach> ",
            "</script>"})
    int getCountByInttraCompanyIdsAndCustomLocationId(@Param("inttraCompanyIdList") List<String> inttraCompanyIdList, @Param("customLocationId") int customLocationId);

    @Select({"<script>", "SELECT COUNT(1) FROM PartnerCustomLocation where customLocationId = #{customLocationId} and statusCode='Active' and " +
            " inttraCompanyId in ", " <foreach item='item' index='index' collection='inttraCompanyIdList' open='(' separator=',' close=')'> #{item} </foreach> ",
            "</script>"})
    int getCountByActiveInttraCompanyIdsAndCustomLocationId(@Param("inttraCompanyIdList") List<String> inttraCompanyIdList, @Param("customLocationId") int customLocationId);

    @Select("SELECT COUNT(1) FROM PartnerCustomLocation " +
            " WHERE inttraCompanyId = #{inttraCompanyId} and customLocationId = #{customLocationId} and " +
            " statusCode = 'Active' ")
    int getCountByInttraCompanyIdAndCustomLocationId(@Param("inttraCompanyId") String inttraCompanyId, @Param("customLocationId") int customLocationId);
}

