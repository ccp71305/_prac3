package com.inttra.mercury.geography.persistence.mapper.aurora;

import com.inttra.mercury.geography.model.*;
import com.inttra.mercury.model.Aka;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * Persist Network Participant to MySQL using MyBatis
 */
public interface SubdivisionMapper {

    @Select("SELECT `Id`, `countryReferenceId`, `standardName`, `latitude`, `longitude`, `statusCode`, `statusDate`, `statusBy`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy` " +
          "FROM `Subdivision` where Id = #{id}")
    @Results(id="SubdivisionResult", value = {
          @Result(column = "Id", property = "id", id = true),
          @Result(column = "standardName", property = "standardName"),
          @Result(column = "countryReferenceId", property = "countryReference"),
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
    Subdivision selectById(int id);

    @Select("SELECT `Id`, `countryReferenceId`, `standardName`, `latitude`, `longitude`, `statusCode`, `statusDate`, `statusBy`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy` " +
          "FROM `Subdivision`")
    @ResultMap("SubdivisionResult")
    List<Subdivision> selectAll();

    @SelectProvider(type = SubdivisionSQLBuilder.class, method = "buildSubdivisionSearchQuery")
    @ResultMap("SubdivisionResult")
    List<Subdivision> select(Subdivision subdivision);

    @Select("select i.id, i.type, i.value, i.effectiveFrom, i.effectiveUntil, i.createdDate, i.createdBy, i.lastModifiedDate, " +
          "i.lastModifiedBy from SubdivisionIdentifier i where i.subdivisionReferenceId = #{id}")
    @Results(id="SubdivisionIdentifierResult", value = {
          @Result(column = "Id", property = "id", id = true),
          @Result(column = "type", property = "type", javaType = SubdivisionIdentifierType.class),
          @Result(column = "effectiveFrom", property = "effectiveFromUtc"),
          @Result(column = "effectiveUntil", property = "effectiveUntilUtc"),
          @Result(column = "createdDate", property = "createdDateUtc"),
          @Result(column = "createdBy", property = "createdBy"),
          @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
          @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
    })
    GeographyIdentifier<SubdivisionIdentifierType> getIdentifier(int id);

    @Select("select a.id, a.alternativeName as value, a.active, a.createdDate as createdDateUtc, a.createdBy, a.lastModifiedDate as lastModifiedDateUtc, " +
          "a.lastModifiedBy from SubdivisionAKA a where a.subdivisionReferenceId = #{id}")
    Aka getAka(int id);

    @Insert("INSERT INTO `Subdivision` (`Id`, `countryReferenceId`, `standardName`, `latitude`, `longitude`, " +
          "`statusCode`, `statusDate`, `statusBy`, `createdBy`, `lastModifiedBy`) " +
          "VALUES (null, #{countryReference, jdbcType=INTEGER, typeHandler=org.apache.ibatis.type.IntegerTypeHandler}, #{standardName}, #{latitude}, #{longitude}, #{status}, #{statusDateUtc}, " +
          "#{statusBy}, #{createdBy}, #{lastModifiedBy});")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Subdivision subdivision);

    @Insert("INSERT INTO `SubdivisionIdentifier` (`Id`, `subdivisionReferenceId`, `type`, `effectiveFrom`, `effectiveUntil`, `value`, " +
          "`createdBy`, `lastModifiedBy`) " +
          "VALUES (null, #{parentId}, #{type, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, #{effectiveFromUtc}, #{effectiveUntilUtc}, #{value}, " +
          "#{createdBy}, #{lastModifiedBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertIdentifiers(GeographyIdentifier<SubdivisionIdentifierType> identifier);

    @Insert("INSERT INTO `SubdivisionAKA` (`Id`, `subdivisionReferenceId`, `alternativeName`, `active`, " +
          "`createdBy`, `lastModifiedBy`) " +
          "VALUES (null, #{parentId}, #{value}, #{active}, #{createdBy}, #{lastModifiedBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertAka(Aka aka);

    @Update("UPDATE `Subdivision` SET `countryReferenceId` = #{countryReference}, `standardName` = #{standardName}, `latitude` = #{latitude}, `longitude` = #{longitude}, " +
          "`statusCode` = #{status}, `statusDate` = #{statusDateUtc}, `statusBy` = #{statusBy}, " +
          "`lastModifiedDate` = NOW(), `lastModifiedBy` = #{lastModifiedBy} WHERE `Id` = #{id}")
    int update(Subdivision subdivision);

    @Update("UPDATE `SubdivisionIdentifier` SET `type` = #{type, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, " +
          "`effectiveFrom` = #{effectiveFromUtc}, `effectiveUntil` = #{effectiveUntilUtc}, `value` = #{value}, " +
          "`lastModifiedDate` = NOW(), `lastModifiedBy` = #{lastModifiedBy} " +
          "WHERE `Id` = #{id}")
    int updateIdentifiers(GeographyIdentifier<SubdivisionIdentifierType> identifier);

    @Update("UPDATE `SubdivisionAKA` SET `alternativeName` = #{value}, `active` = #{active}," +
          "`lastModifiedDate` = NOW(), `lastModifiedBy` = #{lastModifiedBy} " +
          "WHERE `Id` = #{id}")
    int updateAka(Aka aka);

    @Delete("DELETE FROM `Subdivision` " +
          "WHERE Id = #{id}")
    int delete(int id);

    @Delete("DELETE FROM `SubdivisionIdentifier` " +
          "WHERE subdivisionReferenceId = #{id}")
    int deleteIdentifiers(int id);

    @Delete("DELETE FROM `SubdivisionAKA` " +
          "WHERE subdivisionReferenceId = #{id}")
    int deleteAka(int id);

    @Delete("DELETE FROM `Subdivision` " +
          "WHERE 1 = 1")
    int deleteAll();

    @Delete("DELETE FROM `SubdivisionIdentifier` " +
          "WHERE 1 = 1")
    int deleteAllIdentifiers();

    @Delete("DELETE FROM `SubdivisionAKA` " +
          "WHERE 1 = 1")
    int deleteAllAka();

    @Select("SELECT " +
            "s.Id, " +
            "s.standardName, " +
            "s.statusCode AS status, " +
            "s.createdDate, " +
            "s.createdBy, " +
            "s.lastModifiedDate, " +
            "s.lastModifiedBy, " +
            "GROUP_CONCAT(CONCAT(si.type, '-', si.value) SEPARATOR '|') AS subdivisionIdentifiers " +
            "FROM Network.Subdivision s " +
            "JOIN Network.SubdivisionIdentifier si " +
            "WHERE s.Id = si.subdivisionReferenceId " +
            "GROUP BY si.subdivisionReferenceId "+
            "LIMIT #{limit} OFFSET #{offset}")
    List<SubdivisionDetail> selectAllSubDivisionToExportWithLimit(@Param("limit") int limit, @Param("offset") int offset);

    @Select("SELECT " +
            "s.Id, " +
            "s.standardName, " +
            "s.statusCode AS status, " +
            "s.createdDate, " +
            "s.createdBy, " +
            "s.lastModifiedDate, " +
            "s.lastModifiedBy, " +
            "GROUP_CONCAT(CONCAT(si.type, '-', si.value) SEPARATOR '|') AS subdivisionIdentifiers " +
            "FROM Network.Subdivision s " +
            "JOIN Network.SubdivisionIdentifier si " +
            "WHERE s.Id = si.subdivisionReferenceId " +
            "GROUP BY si.subdivisionReferenceId ")
    List<SubdivisionDetail> selectAllSubDivisionToExport();
}
