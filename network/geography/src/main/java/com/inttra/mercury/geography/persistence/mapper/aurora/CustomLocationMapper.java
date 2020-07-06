package com.inttra.mercury.geography.persistence.mapper.aurora;

import com.inttra.mercury.geography.model.CustomLocation;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface CustomLocationMapper {

    @Insert("INSERT INTO `CustomLocation` (`Id`, `unlocCode`, `countryReferenceId`, `subdivisionReferenceId`, `standardName`, " +
            "`statusCode`, `createdBy`, `lastModifiedBy`, `createdDate`, `lastModifiedDate`) " +
            "VALUES (null, #{unlocCode, jdbcType=VARCHAR, typeHandler=org.apache.ibatis.type.StringTypeHandler}, #{countryReference, jdbcType=INTEGER, typeHandler=org.apache.ibatis.type.IntegerTypeHandler}, #{subdivisionReference, jdbcType=INTEGER, typeHandler=org.apache.ibatis.type.IntegerTypeHandler}, #{standardName, jdbcType=VARCHAR, typeHandler=org.apache.ibatis.type.StringTypeHandler}, #{status, jdbcType=VARCHAR, typeHandler=org.apache.ibatis.type.StringTypeHandler}, " +
            "#{createdBy, jdbcType=VARCHAR, typeHandler=org.apache.ibatis.type.StringTypeHandler}, #{lastModifiedBy, jdbcType=VARCHAR, typeHandler=org.apache.ibatis.type.StringTypeHandler}, NOW(), NOW());")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(CustomLocation customLocation);

  @Select(" SELECT cl.Id, cl.unlocCode, cl.countryReferenceId, c.standardName as countryName, cl.subdivisionReferenceId, " +
              " s.standardName as subdivisionName, cl.standardName, cl.statusCode, cl.createdDate, cl.createdBy, " +
          " cl.lastModifiedDate, cl.lastModifiedBy  FROM CustomLocation cl " +
          " INNER JOIN Subdivision s on cl.subdivisionReferenceId = s.Id " +
          " INNER JOIN Country c on cl.countryReferenceId = c.Id where cl.Id = #{id}")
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
  CustomLocation selectById(int id);

    @Update("UPDATE `CustomLocation` SET `countryReferenceId` = #{countryReference}, `subdivisionReferenceId` = #{subdivisionReference}, `standardName` = #{standardName}, " +
            "`statusCode` = #{status}, `lastModifiedDate` = NOW(), `lastModifiedBy` = #{lastModifiedBy} WHERE `Id` = #{id}")
    int update(CustomLocation customLocation);

    @Update("UPDATE `CustomLocation` SET `statusCode` = 'Inactive', `lastModifiedBy` = #{lastModifiedBy}, `lastModifiedDate` = NOW() " +
            "WHERE Id = #{id}")
    int delete(@Param("id") int id, @Param("lastModifiedBy") String lastModifiedBy);

    @Select(" SELECT cl.Id, cl.unlocCode, cl.countryReferenceId, c.standardName as countryName, cl.subdivisionReferenceId, " +
          " s.standardName as subdivisionName, cl.standardName, cl.statusCode, cl.createdDate, cl.createdBy, cl.lastModifiedDate, " +
          " cl.lastModifiedBy FROM CustomLocation cl " +
          " INNER JOIN Subdivision s on cl.subdivisionReferenceId = s.Id " +
          " INNER JOIN Country c on cl.countryReferenceId = c.Id where cl.unlocCode = #{unlocCode} AND cl.statusCode='Active'")
    @ResultMap("CustomLocationResult")
    CustomLocation select(String unlocCode);

    @Select(" SELECT cl.Id, cl.unlocCode, cl.countryReferenceId, c.standardName as countryName, cl.subdivisionReferenceId, " +
          " s.standardName as subdivisionName, cl.standardName, cl.statusCode, cl.createdDate, cl.createdBy, cl.lastModifiedDate, " +
          " cl.lastModifiedBy FROM CustomLocation cl " +
          " INNER JOIN Subdivision s on cl.subdivisionReferenceId = s.Id " +
          " INNER JOIN Country c on cl.countryReferenceId = c.Id where cl.unlocCode = #{unlocCode}")
    @ResultMap("CustomLocationResult")
    CustomLocation selectIgnoreStatus(String unlocCode);



    @Select("SELECT cl.Id, cl.unlocCode, cl.countryReferenceId, c.standardName as countryName, cl.subdivisionReferenceId, " +
          " s.standardName as subdivisionName, cl.standardName, cl.statusCode, cl.createdDate, cl.createdBy, " +
          " cl.lastModifiedDate, cl.lastModifiedBy FROM CustomLocation cl " +
          " INNER JOIN Subdivision s on cl.subdivisionReferenceId = s.Id " +
          " INNER JOIN Country c on cl.countryReferenceId = c.Id where cl.statusCode='Active'")
    @ResultMap("CustomLocationResult")
    List<CustomLocation> selectAll();

    @Select("SELECT COUNT(1) FROM LocationIdentifier WHERE value = #{unlocCode} AND type='UNLOCODE'")
    int getLocIdentifierCount(String unlocCode);

    @Select("SELECT COUNT(1) FROM CustomLocation WHERE unlocCode = #{unlocCode} AND `statusCode` = 'Active'")
    int getCustomLocationCount(String unlocCode);

}
