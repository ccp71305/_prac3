package com.inttra.mercury.geography.persistence.mapper.aurora;

import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.LocationFunction;
import com.inttra.mercury.geography.model.LocationIdentifierAssociation;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.model.Aka;
import org.apache.ibatis.annotations.Many;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;

import java.time.LocalDate;
import java.util.List;

/**
 * Persist Network Participant to MySQL using MyBatis
 */
public interface GeographyMapper {

    String GEOGRAPHY_PROJECTION = "select l.id as id, c.Id as countryId, ci.value as countryCode, c.standardname as countryName, " +
            "si.value as subdivisionCode, s.standardName as subdivisionName, l.standardName as locationName, " +
            "l.statusCode as status, li.value as unLocode from Location l " +
            "Left Join Country c ON l.countryReferenceId = c.Id " +
            "Left Join CountryIdentifier ci on l.countryReferenceId = ci.countryReferenceId and ci.type = 'ISOAlpha2' " +
            "Left Join Subdivision s ON l.subdivisionReferenceId = s.Id " +
            "Left Join SubdivisionIdentifier si on l.subdivisionReferenceId = si.subdivisionReferenceId and ci.type = 'ISO3166_2' " +
            "Left Join LocationIdentifier li ON li.locationReferenceId = l.Id and li.type = 'UNLOCODE' and li.effectiveUntil is null";

    @Select(GEOGRAPHY_PROJECTION + " where l.Id = #{id} LIMIT 1")
    @Results(id = "GeographyResult", value = {
            @Result(column = "id", property = "locationId", id = true),
            @Result(column = "locationName", property = "locationName"),
            @Result(column = "subdivisionCode", property = "subdivisionCode"),
            @Result(column = "subdivisionName", property = "subdivisionName"),
            @Result(column = "countryId", property = "countryId"),
            @Result(column = "countryCode", property = "countryCode"),
            @Result(column = "countryName", property = "countryName"),
            @Result(column = "identifierId", property = "identifiers", javaType = List.class,
                    many = @Many(select = "getIdentifier")),
            @Result(column = "id", property = "aka", javaType = List.class,
                many = @Many(select = "getAka")),
            @Result(column = "id", property = "identifierAssociations", javaType = List.class,
                many = @Many(select = "getLocationIdentifierAssociation")),
            @Result(column = "id", property = "functions", javaType = List.class,
                    many = @Many(select = "getLocationFunctions"))
    })
    Geography selectById(int id);

    @Select(GEOGRAPHY_PROJECTION)
    @Results(id = "GeographyResults", value = {
          @Result(column = "id", property = "locationId", id = true),
          @Result(column = "locationName", property = "locationName"),
            @Result(column = "subdivisionCode", property = "subdivisionCode"),
            @Result(column = "subdivisionName", property = "subdivisionName"),
            @Result(column = "countryCode", property = "countryCode"),
            @Result(column = "countryName", property = "countryName"),
          @Result(column = "unLocode", property = "unLocode")
    })
    List<Geography> selectAll();

    @SelectProvider(type = GeographySqlBuilder.class, method = "buildLocationCodeQuery")
    @Results(value = {
            @Result(column = "id", property = "locationId", id = true),
            @Result(column = "locationName", property = "locationName"),
            @Result(column = "subdivisionName", property = "subdivisionName"),
            @Result(column = "countryId", property = "countryId"),
            @Result(column = "countryName", property = "countryName"),
            @Result(column = "id", property = "identifiers", javaType = List.class,
                many = @Many(select = "getIdentifier")),
            @Result(column = "id", property = "aka", javaType = List.class,
                many = @Many(select = "getAka")),
            @Result(column = "id", property = "identifierAssociations", javaType = List.class,
                many = @Many(select = "getLocationIdentifierAssociation")),
            @Result(column = "id", property = "functions", javaType = List.class,
                    many = @Many(select = "getLocationFunctions"))
    })
    List<Geography> selectByLocationCode(String locationCode, LocalDate effectiveDate);

    @SelectProvider(type = GeographySqlBuilder.class, method = "buildLocationCodesQuery")
    @Results(value = {
            @Result(column = "id", property = "locationId", id = true),
            @Result(column = "locationName", property = "locationName"),
            @Result(column = "subdivisionName", property = "subdivisionName"),
            @Result(column = "countryName", property = "countryName"),
            @Result(column = "id", property = "identifiers", javaType = List.class,
                many = @Many(select = "getIdentifier")),
            @Result(column = "id", property = "aka", javaType = List.class,
                many = @Many(select = "getAka")),
            @Result(column = "id", property = "identifierAssociations", javaType = List.class,
                many = @Many(select = "getLocationIdentifierAssociation")),
            @Result(column = "id", property = "functions", javaType = List.class,
                    many = @Many(select = "getLocationFunctions"))
    })
    List<Geography> selectByLocationCodes(@Param("locationCodes") List<String> locationCodes);

    @SelectProvider(type = GeographySqlBuilder.class, method = "buildLocationQueryByCountryAndSubdivision")
    @Results(value = {
            @Result(column = "id", property = "locationId", id = true),
            @Result(column = "locationName", property = "locationName"),
            @Result(column = "countryId", property = "countryId"),
            @Result(column = "subdivisionName", property = "subdivisionName"),
            @Result(column = "countryName", property = "countryName"),
            @Result(column = "unLocode", property = "unLocode")
    })
    List<Geography> selectByCountryAndSubDivision(@Param("countryReferenceId") Integer countryReferenceId, @Param("subdivisionReferenceId") Integer subdivisionReferenceId);

    @Select(GEOGRAPHY_PROJECTION +
            " Left Join LocationFunction lf ON lf.locationReferenceId = l.Id WHERE lf.functionCode = #{function}")
    @ResultMap("GeographyResults")
    List<Geography> selectAllByFunction(String function);

    @Select("select i.id, i.locationReferenceId, i.type, i.value, i.effectiveFrom, i.effectiveUntil, " +
            "i.createdDate , i.createdBy, i.lastModifiedDate, " +
          "i.lastModifiedBy from LocationIdentifier i where i.locationReferenceId = #{id} ")
    @Results(id="LocationIdentifierResult", value = {
          @Result(column = "Id", property = "id", id = true),
          @Result(column = "locationReferenceId", property = "parentId", id = true),
          @Result(column = "type", property = "type", javaType = LocationIdentifierType.class),
          @Result(column = "effectiveFrom", property = "effectiveFromUtc"),
          @Result(column = "effectiveUntil", property = "effectiveUntilUtc"),
          @Result(column = "createdDate", property = "createdDateUtc"),
          @Result(column = "createdBy", property = "createdBy"),
          @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
          @Result(column = "lastModifiedBy", property = "lastModifiedBy")
    })
    List<GeographyIdentifier<LocationIdentifierType>> getIdentifier(int id);

    @Select("select i.id, i.locationReferenceId, i.type, i.value, i.effectiveFrom, i.effectiveUntil, " +
            "i.createdDate , i.createdBy, i.lastModifiedDate, " +
            "i.lastModifiedBy from LocationIdentifier i where i.id = #{id} ")
    @ResultMap("LocationIdentifierResult")
    GeographyIdentifier<LocationIdentifierType> getIdentifierByValueDate(int id);

    @Select("select i.id, i.locationReferenceId, i.type, i.value, i.effectiveFrom , i.effectiveUntil, " +
          "i.createdDate, i.createdBy, i.lastModifiedDate, " +
          "i.lastModifiedBy from LocationIdentifier i where i.type = 'UNLOCODE' ")
    @ResultMap("LocationIdentifierResult")
    List<GeographyIdentifier<LocationIdentifierType>> getAllIdentifiers();

    @Select("select a.id, a.locationReferenceId as parentId, a.alternativeName as value, a.active, a.createdDate as createdDateUtc, a.createdBy, a.lastModifiedDate as lastModifiedDateUtc, " +
          "a.lastModifiedBy from LocationAKA a where a.locationReferenceId = #{id}")
    List<Aka> getAka(int id);

    @Select("select a.id, a.locationReferenceId as parentId, a.alternativeName as value, a.active, a.createdDate as createdDateUtc, a.createdBy, a.lastModifiedDate as lastModifiedDateUtc, " +
          "a.lastModifiedBy from LocationAKA a")
    List<Aka> getAllAka();

    @Select("select a.id, a.locationReferenceId as parentId, a.type as type, a.value as value, a.active, a.createdDate as createdDateUtc, a.createdBy, a.lastModifiedDate as lastModifiedDateUtc, " +
          "a.lastModifiedBy from LocationIdentifierAssociation a where a.locationReferenceId = #{id}")
    List<LocationIdentifierAssociation> getLocationIdentifierAssociation(int id);

    @Select("select a.id, a.locationReferenceId as parentId, a.type as type, a.value as value, a.active, a.createdDate as createdDateUtc, a.createdBy, a.lastModifiedDate as lastModifiedDateUtc, " +
          "a.lastModifiedBy from LocationIdentifierAssociation a")
    List<LocationIdentifierAssociation> getAllLocationIdentifierAssociation();

    @Select({"select a.id, a.functionCode, a.active, a.createdDate as createdDateUtc, a.createdBy, a.lastModifiedDate as lastModifiedDateUtc,",
            "a.lastModifiedBy from LocationFunction a where a.locationReferenceId = #{id}"})
    List<LocationFunction> getLocationFunctions(int id);

    @Select({"select a.id, a.locationReferenceId, a.functionCode, a.active, a.createdDate as createdDateUtc, a.createdBy, a.lastModifiedDate as lastModifiedDateUtc,",
            "a.lastModifiedBy from LocationFunction a"})
    List<LocationFunction> getAllLocationFunctions();

    @Select({"SELECT standardName FROM Location where Id = #{id}"})
    String getLocationNameById(Integer id);

    @Select("SELECT " +
            "l.`Id` AS locationId, " +
            "l.`standardName` AS locationName, " +
            "l.`countryReferenceId` AS countryReference, " +
            "l.`subdivisionReferenceId` AS subdivisionReference, " +
            "l.`statusCode` AS status, " +
            "l.`createdDate`, " +
            "l.`createdBy`, " +
            "l.`lastModifiedDate`, " +
            "l.`lastModifiedBy`, " +
            "GROUP_CONCAT(CONCAT(li.`type`, '-', li.`value`) SEPARATOR '|') AS locationIdentifiers " +
            "FROM `Location` l " +
            "JOIN `LocationIdentifier` li " +
            "WHERE l.Id = li.locationReferenceId " +
            "GROUP BY l.`Id`")
    List<Geography> getAllGeographyToExport();
}
