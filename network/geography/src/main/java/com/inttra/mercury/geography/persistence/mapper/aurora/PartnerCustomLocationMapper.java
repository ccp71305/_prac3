package com.inttra.mercury.geography.persistence.mapper.aurora;

import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocationRequest;
import com.inttra.mercury.geography.model.PartnerCustomLocation;
import org.apache.ibatis.annotations.Delete;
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
            "`statusCode`='Inactive', `lastModifiedDate` = NOW(), `lastModifiedBy` = #{deletedBy} WHERE inttraCompanyId=#{inttraCompanyId} AND `customLocationId` = #{customLocationId}")
    int delete(@Param("inttraCompanyId") int inttraCompanyId, @Param("customLocationId") int customLocationId, @Param("deletedBy") String deletedBy );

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

    @Delete("DELETE FROM `Network`.`PartnerCustomLocation` WHERE Id IN (#{ids})")
    int deletePartnerCustomLocations(List<Integer> ids);
}