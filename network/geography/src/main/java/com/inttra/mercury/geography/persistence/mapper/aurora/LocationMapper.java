package com.inttra.mercury.geography.persistence.mapper.aurora;

import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.LocationFunction;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.model.Aka;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Many;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * Persist Network Participant to MySQL using MyBatis
 */
public interface LocationMapper {

    @Select("SELECT `Id`, `countryReferenceId`, `subdivisionReferenceId`, `standardName`, `latitude`, `longitude`, `statusCode`, `statusDate`, `statusBy`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy` " +
          "FROM `Location` where Id = #{id}")
    @Results(id="LocationResult", value = {
          @Result(column = "Id", property = "id", id = true),
          @Result(column = "standardName", property = "standardName"),
          @Result(column = "countryReferenceId", property = "countryReference"),
          @Result(column = "subdivisionReferenceId", property = "subdivisionReference" ),
          @Result(column = "latitude", property = "latitude"),
          @Result(column = "longitude", property = "longitude"),
          @Result(column = "statusCode", property = "status"),
          @Result(column = "statusDate", property = "statusDateUtc"),
          @Result(column = "statusBy", property = "statusBy"),
          @Result(column = "createdDate", property = "createdDateUtc"),
          @Result(column = "createdBy", property = "createdBy"),
          @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
          @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
          @Result(property = "aka", column = "id", javaType = List.class,
                many = @Many(select = "getAka")),
          @Result(property = "identifiers", column = "id", javaType = List.class,
                many = @Many(select = "getIdentifier")),
          @Result(property = "functions", column = "id", javaType = List.class,
                many = @Many(select = "getFunction"))
    })
    Location selectById(int id);

    @Select("SELECT count(l.Id), l.countryReferenceId, l.subdivisionReferenceId,l.standardName, l.latitude, l.longitude, l.statusCode, l.statusDate, l.statusBy, l.createdDate, l.createdBy, l.lastModifiedDate, l.lastModifiedBy \n" +
            "          FROM Location l" +
            "          LEFT OUTER JOIN Country c on  c.Id = l.countryReferenceId " +
            "          LEFT OUTER JOIN  EmbargoedCountry ec ON c.Id = ec.countryId " +
            "          where ec.Id  is NULL ")
    @ResultMap("LocationResult")
    List<Location> selectAll();

    @SelectProvider(type = LocationSQLBuilder.class, method = "buildLocationSearchQuery")
    @ResultMap("LocationResult")
    List<Location> select(Location location);

    @Select("select i.id, i.type, i.value, i.effectiveFrom , i.effectiveUntil, i.createdDate, i.createdBy, i.lastModifiedDate, " +
          "i.lastModifiedBy from LocationIdentifier i where i.locationReferenceId = #{id}")
    @Results(id="LocationIdentifierResult", value = {
          @Result(column = "Id", property = "id", id = true),
          @Result(column = "type", property = "type", javaType = LocationIdentifierType.class),
          @Result(column = "effectiveFrom", property = "effectiveFromUtc"),
          @Result(column = "effectiveUntil", property = "effectiveUntilUtc"),
          @Result(column = "createdDate", property = "createdDateUtc"),
          @Result(column = "createdBy", property = "createdBy"),
          @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
          @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
    })
    GeographyIdentifier<LocationIdentifierType> getIdentifier(int id);

    @Select("select a.id, a.alternativeName as value, a.active, a.createdDate as createdDateUtc, a.createdBy, a.lastModifiedDate as lastModifiedDateUtc, " +
          "a.lastModifiedBy from LocationAKA a where a.locationReferenceId = #{id}")
    Aka getAka(int id);

    @Select("select a.id, a.functionCode, a.active, a.createdDate as createdDateUtc, a.createdBy, a.lastModifiedDate as lastModifiedDateUtc, " +
          "a.lastModifiedBy from LocationFunction a where a.locationReferenceId = #{id}")
    LocationFunction getFunction(int id);

    @Insert("INSERT INTO `Location` (`Id`, `countryReferenceId`, `subdivisionReferenceId`, `standardName`, `latitude`, `longitude`, " +
          "`statusCode`, `statusDate`, `statusBy`, `createdBy`, `lastModifiedBy`) " +
          "VALUES (null, #{countryReference, jdbcType=INTEGER, typeHandler=org.apache.ibatis.type.IntegerTypeHandler}, #{subdivisionReference, jdbcType=INTEGER, typeHandler=org.apache.ibatis.type.IntegerTypeHandler}, #{standardName}, #{latitude}, #{longitude}, #{status}, #{statusDateUtc}, " +
          "#{statusBy}, #{createdBy}, #{lastModifiedBy});")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Location location);
    @Insert("INSERT INTO `LocationIdentifier` (`Id`, `locationReferenceId`, `type`, `effectiveFrom`, `effectiveUntil`, `value`, " +
          "`createdBy`, `lastModifiedBy`) " +
          "VALUES (null, #{parentId}, #{type, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, #{effectiveFromUtc}, #{effectiveUntilUtc}, #{value}, " +
          "#{createdBy}, #{lastModifiedBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertIdentifiers(GeographyIdentifier<LocationIdentifierType> identifier);

    @Insert("INSERT INTO `LocationAKA` (`Id`, `locationReferenceId`, `alternativeName`, `active`, " +
          "`createdBy`, `lastModifiedBy`) " +
          "VALUES (null, #{parentId}, #{value}, #{active}, #{createdBy}, #{lastModifiedBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertAka(Aka aka);


    @Insert("INSERT INTO `LocationFunction` (`Id`, `locationReferenceId`, `functionCode`, `active`, " +
          "`createdBy`, `lastModifiedBy`) " +
          "VALUES (null, #{locationReferenceId}, #{functionCode}, #{active}, #{createdBy}, #{lastModifiedBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertLocationFunction(LocationFunction locationFunction);

    @Update("UPDATE `Location` SET `countryReferenceId` = #{countryReference}, `subdivisionReferenceId` = #{subdivisionReference},`standardName` = #{standardName}, `latitude` = #{latitude}, `longitude` = #{longitude}, " +
          "`statusCode` = #{status}, `statusDate` = #{statusDateUtc}, `statusBy` = #{statusBy}, " +
          "`lastModifiedDate` = NOW(), `lastModifiedBy` = #{lastModifiedBy} WHERE `Id` = #{id}")
    int update(Location location);

    @Update("UPDATE `LocationIdentifier` SET `type` = #{type, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, " +
          "`effectiveFrom` = #{effectiveFromUtc}, `effectiveUntil` = #{effectiveUntilUtc}, `value` = #{value}, " +
          "`lastModifiedDate` = NOW(), `lastModifiedBy` = #{lastModifiedBy} " +
          "WHERE `Id` = #{id}")
    int updateIdentifiers(GeographyIdentifier<LocationIdentifierType> identifier);

    @Update("UPDATE `LocationAKA` SET `alternativeName` = #{value}, `active` = #{active}," +
          "`lastModifiedDate` = NOW(), `lastModifiedBy` = #{lastModifiedBy} " +
          "WHERE `Id` = #{id}")
    int updateAka(Aka aka);

    @Update("UPDATE `LocationFunction` SET `functionCode` = #{functionCode}, `active` = #{active}," +
          "`lastModifiedDate` = NOW(), `lastModifiedBy` = #{lastModifiedBy} " +
          "WHERE `Id` = #{id}")
    int updateLocationFunction(LocationFunction locationFunction);

    @Delete("DELETE FROM `Location` " +
          "WHERE Id = #{id}")
    int delete(int id);

    @Delete("DELETE FROM `LocationIdentifier` " +
          "WHERE locationReferenceId = #{id}")
    int deleteIdentifiers(int id);

    @Delete("DELETE FROM `LocationAKA` " +
          "WHERE locationReferenceId = #{id}")
    int deleteAka(int id);

    @Delete("DELETE FROM `LocationFunction` " +
          "WHERE locationReferenceId = #{id}")
    int deleteLocationFunction(int id);

    @Delete("DELETE FROM `Location` " +
          "WHERE 1 = 1")
    int deleteAll();

    @Delete("DELETE FROM `LocationIdentifier` " +
          "WHERE 1 = 1")
    int deleteAllIdentifiers();

    @Delete("DELETE FROM `LocationAKA` " +
          "WHERE 1 = 1")
    int deleteAllAka();

    @Delete("DELETE FROM `LocationFunction` " +
          "WHERE 1 = 1")
    int deleteAllLocationFunction();

}
