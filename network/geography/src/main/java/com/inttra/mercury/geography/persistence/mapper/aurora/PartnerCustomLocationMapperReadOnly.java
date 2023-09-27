package com.inttra.mercury.geography.persistence.mapper.aurora;

import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocation;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface PartnerCustomLocationMapperReadOnly {

    @Select(" SELECT cl.Id, cl.unlocCode, cl.countryReferenceId, c.standardName as countryName, ci.value as countryCode, cl.subdivisionReferenceId, " +
            " s.standardName as subdivisionName, cl.standardName, cl.statusCode, cl.createdDate, cl.createdBy, " +
            " cl.lastModifiedDate, cl.lastModifiedBy FROM PartnerCustomLocation pcl " +
            " LEFT JOIN CustomLocation cl on pcl.customLocationId = cl.Id " +
            " LEFT JOIN Subdivision s on cl.subdivisionReferenceId = s.Id " +
            " LEFT JOIN Country c on cl.countryReferenceId = c.Id " +
            " LEFT JOIN CountryIdentifier ci on cl.countryReferenceId = ci.countryReferenceId and ci.type = 'ISOAlpha2' where pcl.inttraCompanyId=#{inttraCompanyId} AND pcl.statusCode='Active' AND cl.statusCode='Active'")
    @Results(
            id = "CustomLocationResult",
            value = {
                    @Result(column = "Id", property = "id", id = true),
                    @Result(column = "unlocCode", property = "unlocCode"),
                    @Result(column = "countryReferenceId", property = "countryReference"),
                    @Result(column = "countryName", property = "countryName"),
                    @Result(column = "countryCode", property = "countryCode"),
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

    @Select("SELECT DISTINCT pcl.inttraCompanyId FROM PartnerCustomLocation pcl where pcl.statusCode = 'Active'")
    List<String> getDistinctCompanyIds();

    @Select({ "<script>",
            "select np.inttraCompanyId from NetworkParticipant np where id in  " +
                    " (select np2.globalParentId from NetworkParticipant np2 where np2.inttraCompanyId in  " +
                    " <foreach item='item' index='index' collection='inttraCompanyIdList' open='(' separator=',' close=')'> #{item} </foreach> ",
            " )",
            "</script>"
    })
    List<String> getParentCompanyIds(@Param("inttraCompanyIdList") List<String> inttraCompanyIdList);

    @Update("SELECT id, inttraCompanyId, customLocationId, statusCode, " +
            " createdDate, createdBy, lastModifiedDate, lastModifiedBy" +
            " FROM `Network`.`PartnerCustomLocation` WHERE customLocationId = #{id}")
    List<PartnerCustomLocation> getPartnerLocations(@Param("id") Integer customLocationId);
}