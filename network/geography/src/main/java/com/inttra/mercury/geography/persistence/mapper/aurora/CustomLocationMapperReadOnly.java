package com.inttra.mercury.geography.persistence.mapper.aurora;

import com.inttra.mercury.geography.model.CustomLocation;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface CustomLocationMapperReadOnly {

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
    @Select(" SELECT cl.Id, cl.unlocCode, cl.countryReferenceId, c.standardName as countryName, cl.subdivisionReferenceId, " +
            " s.standardName as subdivisionName, cl.standardName, cl.statusCode, cl.createdDate, cl.createdBy, cl.lastModifiedDate, " +
            " cl.lastModifiedBy FROM CustomLocation cl " +
            " LEFT JOIN Subdivision s on cl.subdivisionReferenceId = s.Id " +
            " LEFT JOIN Country c on cl.countryReferenceId = c.Id "+
            " LEFT OUTER JOIN EmbargoedCountry ec ON c.Id = ec.countryId "+
            " WHERE ec.Id  is NULL AND cl.unlocCode = #{unlocCode}" )
    CustomLocation selectIgnoreStatus(String unlocCode);

    @Select("SELECT cl.Id, cl.unlocCode, cl.countryReferenceId, c.standardName as countryName, cl.subdivisionReferenceId, " +
            " s.standardName as subdivisionName, cl.standardName, cl.statusCode, cl.createdDate, cl.createdBy, " +
            " cl.lastModifiedDate, cl.lastModifiedBy FROM CustomLocation cl " +
            " LEFT JOIN Subdivision s on cl.subdivisionReferenceId = s.Id " +
            " LEFT JOIN Country c on cl.countryReferenceId = c.Id"+
            " LEFT OUTER JOIN EmbargoedCountry ec ON c.Id = ec.countryId "+
            " WHERE ec.Id  is NULL ;")
    @ResultMap("CustomLocationResult")
    List<CustomLocation> selectAll();

    @Select("SELECT cl.Id, cl.unlocCode, cl.countryReferenceId, c.standardName as countryName, cl.subdivisionReferenceId, " +
            " s.standardName as subdivisionName, cl.standardName, cl.statusCode, cl.createdDate, cl.createdBy, " +
            " cl.lastModifiedDate, cl.lastModifiedBy FROM CustomLocation cl " +
            " LEFT JOIN Subdivision s on cl.subdivisionReferenceId = s.Id " +
            " LEFT JOIN Country c on cl.countryReferenceId = c.Id "+
            " LEFT OUTER JOIN  EmbargoedCountry ec ON c.Id = ec.countryId"+
            " where (cl.standardName RLIKE #{standardName} or cl.unlocCode RLIKE #{standardName}) AND cl.statusCode='Active' AND ec.Id  is NULL")
    @ResultMap("CustomLocationResult")
    List<CustomLocation> selectCustomLocationsByName(String standardName);

    @Select(" SELECT cl.Id, cl.unlocCode, cl.countryReferenceId, c.standardName as countryName, cl.subdivisionReferenceId, " +
            " s.standardName as subdivisionName, cl.standardName, cl.statusCode, cl.createdDate, cl.createdBy, cl.lastModifiedDate, " +
            " cl.lastModifiedBy FROM CustomLocation cl" +
            " LEFT JOIN Subdivision s on cl.subdivisionReferenceId = s.Id" +
            " LEFT JOIN Country c on cl.countryReferenceId = c.Id"+
            " LEFT OUTER JOIN  EmbargoedCountry ec ON c.Id = ec.countryId"+
            " WHERE cl.unlocCode = #{unlocCode} AND ec.Id  is NULL AND cl.statusCode='Active'")
    @ResultMap("CustomLocationResult")
    CustomLocation select(String unlocCode);

    @Update("SELECT cl.Id, cl.unlocCode, cl.countryReferenceId, c.standardName as countryName, cl.subdivisionReferenceId, " +
            " cl.standardName, cl.statusCode, cl.createdDate, cl.createdBy, cl.lastModifiedDate, cl.lastModifiedBy " +
            " FROM `Network`.`CustomLocation` cl WHERE countryReferenceId = #{countryId}")
    List<CustomLocation> getByCountryId(@Param("countryId") int countryId);

    @Update("SELECT cl.Id, cl.unlocCode, cl.countryReferenceId, c.standardName as countryName, cl.subdivisionReferenceId, " +
            " cl.standardName, cl.statusCode, cl.createdDate, cl.createdBy, cl.lastModifiedDate, cl.lastModifiedBy " +
            " FROM `Network`.`CustomLocation` WHERE subdivisionReferenceId = #{subDivisionId}")
    List<CustomLocation>  getBySubDivisionId(@Param("subDivisionId") int subDivisionId);

}
