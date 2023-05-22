package com.inttra.mercury.geography.persistence.mapper.aurora;

import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.CountryIdentifierType;
import com.inttra.mercury.geography.model.CountryDetail;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.model.Aka;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * Persist Network Participant to MySQL using MyBatis
 */
public interface CountryMapper {

    @Select("SELECT `Id`, `standardName`, `latitude`, `longitude`, `statusCode`, `statusDate`, `statusBy`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy` " +
          "FROM `Country` where Id = #{id}")
    @Results(id="CountryResult", value = {
          @Result(column = "Id", property = "id", id = true),
          @Result(column = "standardName", property = "standardName"),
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
                many = @Many(select = "getIdentifier"))
    })
    Country selectById(int id);

    @Select("SELECT `Id`, `standardName`, `latitude`, `longitude`, `statusCode`, `statusDate`, `statusBy`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy` " +
          "FROM `Country`")
    @ResultMap("CountryResult")
    List<Country> selectAll();

    @SelectProvider(type = CountrySQLBuilder.class, method = "buildCountrySearchQuery")
    @ResultMap("CountryResult")
    List<Country> select(Country country);

    @Select("select i.id, i.type, i.value, i.effectiveFrom, i.effectiveUntil, i.createdDate, i.createdBy, i.lastModifiedDate, " +
          "i.lastModifiedBy from CountryIdentifier i where i.countryReferenceId = #{id}")
    @Results(id="CountryIdentifierResult", value = {
          @Result(column = "Id", property = "id", id = true),
          @Result(column = "type", property = "type", javaType = CountryIdentifierType.class),
          @Result(column = "effectiveFrom", property = "effectiveFromUtc"),
          @Result(column = "effectiveUntil", property = "effectiveUntilUtc"),
          @Result(column = "createdDate", property = "createdDateUtc"),
          @Result(column = "createdBy", property = "createdBy"),
          @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
          @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
    })
    GeographyIdentifier<CountryIdentifierType> getIdentifier(int id);

    @Select("select a.id, a.countryReferenceId as parentId, a.alternativeName as value, a.active, a.createdDate as createdDateUtc, a.createdBy, a.lastModifiedDate as lastModifiedDateUtc, " +
          "a.lastModifiedBy from CountryAKA a where a.countryReferenceId = #{id}")
    Aka getAka(int id);

    @Insert("INSERT INTO `Country` (`Id`, `standardName`, `latitude`, `longitude`, " +
          "`statusCode`, `statusDate`, `statusBy`, `createdBy`, `lastModifiedBy`) " +
          "VALUES (null, #{standardName}, #{latitude}, #{longitude}, #{status}, #{statusDateUtc}, " +
          "#{statusBy}, #{createdBy}, #{lastModifiedBy});")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Country country);

    @Insert("INSERT INTO `CountryIdentifier` (`Id`, `countryReferenceId`, `type`, `effectiveFrom`, `effectiveUntil`, `value`, " +
          "`createdBy`, `lastModifiedBy`) " +
          "VALUES (null, #{parentId}, #{type, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, #{effectiveFromUtc}, #{effectiveUntilUtc}, #{value}, " +
          "#{createdBy}, #{lastModifiedBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertIdentifiers(GeographyIdentifier<CountryIdentifierType> identifier);

    @Insert("INSERT INTO `CountryAKA` (`Id`, `countryReferenceId`, `alternativeName`, `active`, " +
          "`createdBy`, `lastModifiedBy`) " +
          "VALUES (null, #{parentId}, #{value}, #{active}, #{createdBy}, #{lastModifiedBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertAka(Aka aka);

    @Update("UPDATE `Country` SET `standardName` = #{standardName}, `latitude` = #{latitude}, `longitude` = #{longitude}, " +
          "`statusCode` = #{status}, `statusDate` = #{statusDateUtc}, `statusBy` = #{statusBy}, " +
          "`lastModifiedDate` = NOW(), `lastModifiedBy` = #{lastModifiedBy} WHERE `Id` = #{id}")
    int update(Country country);

    @Update("UPDATE `CountryIdentifier` SET `type` = #{type, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, " +
          "`effectiveFrom` = #{effectiveFromUtc}, `effectiveUntil` = #{effectiveUntilUtc}, `value` = #{value}, " +
          "`lastModifiedDate` = NOW(), `lastModifiedBy` = #{lastModifiedBy} " +
          "WHERE `Id` = #{id}")
    int updateIdentifiers(GeographyIdentifier<CountryIdentifierType> identifier);

    @Update("UPDATE `CountryAKA` SET `alternativeName` = #{value}, `active` = #{active}," +
          "`lastModifiedDate` = NOW(), `lastModifiedBy` = #{lastModifiedBy} " +
          "WHERE `Id` = #{id}")
    int updateAka(Aka aka);

    @Delete("DELETE FROM `Country` " +
          "WHERE Id = #{id}")
    int delete(int id);

    @Delete("DELETE FROM `CountryIdentifier` " +
          "WHERE countryReferenceId = #{id}")
    int deleteIdentifiers(int id);

    @Delete("DELETE FROM `CountryAKA` " +
          "WHERE countryReferenceId = #{id}")
    int deleteAka(int id);

    @Delete("DELETE FROM `Country` " +
          "WHERE 1 = 1")
    int deleteAll();

    @Delete("DELETE FROM `CountryIdentifier` " +
          "WHERE 1 = 1")
    int deleteAllIdentifiers();

    @Delete("DELETE FROM `CountryAKA` " +
          "WHERE 1 = 1")
    int deleteAllAka();


    @Select("SELECT " +
            "c.Id, " +
            "c.standardName, " +
            "c.statusCode AS status, " +
            "c.createdDate, " +
            "c.createdBy, " +
            "c.lastModifiedDate, " +
            "c.lastModifiedBy, " +
            "GROUP_CONCAT(CONCAT(ci.type, '-', ci.value) SEPARATOR '|') AS countryIdentifiers " +
            "FROM Network.Country c " +
            "JOIN Network.CountryIdentifier ci " +
            "WHERE c.Id = ci.countryReferenceId " +
            "GROUP BY ci.countryReferenceId " +
            "LIMIT #{limit} OFFSET #{offset}")
    List<CountryDetail> selectAllCountryToExportWithLimit(@Param("limit") int limit, @Param("offset") int offset);


    @Select("SELECT " +
            "c.Id, " +
            "c.standardName, " +
            "c.statusCode AS status, " +
            "c.createdDate, " +
            "c.createdBy, " +
            "c.lastModifiedDate, " +
            "c.lastModifiedBy, " +
            "GROUP_CONCAT(CONCAT(ci.type, '-', ci.value) SEPARATOR '|') AS countryIdentifiers " +
            "FROM Network.Country c " +
            "JOIN Network.CountryIdentifier ci " +
            "WHERE c.Id = ci.countryReferenceId " +
            "GROUP BY ci.countryReferenceId ")
    List<CountryDetail> selectAllCountryToExport();
}
