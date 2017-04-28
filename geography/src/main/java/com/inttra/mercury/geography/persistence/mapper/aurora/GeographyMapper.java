package com.inttra.mercury.geography.persistence.mapper.aurora;

import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.LocationFunction;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * Persist Network Participant to MySQL using MyBatis
 */
public interface GeographyMapper {

    @Select("select c.standardname as countryName, s.standardName as subdivisionName, l.standardName as locationName, l.statusCode as status " +
          "from Network.Location l Left Join (Network.Country c, Network.Subdivision s) ON  (l.countryReferenceId = c.Id and l.subdivisionReferenceId = s.Id) where l.Id = #{id}")
    @Results(id="GeographyResult", value = {
          @Result(column = "Id", property = "id", id = true),
          @Result(column = "locationName", property = "standardName"),
          @Result(column = "subdivisionName", property = "subdivisionName"),
          @Result(column = "countryName", property = "countryName" ),
          @Result(column = "status", property = "status" ),
          @Result(property = "identifiers", column = "id", javaType = List.class,
                many = @Many(select = "getIdentifier")),
          @Result(property = "functions", column = "id", javaType = List.class,
                many = @Many(select = "getFunction"))
    })
    Geography selectById(int id);

    @Select("select c.standardname as countryName, s.standardName as subdivisionName, l.standardName as locationName, l.statusCode as status " +
          "from Network.Location l Left Join (Network.Country c, Network.Subdivision s) ON  (l.countryReferenceId = c.Id and l.subdivisionReferenceId = s.Id)")
    @ResultMap("GeographyResult")
    List<Geography> selectAll();

    @SelectProvider(type = LocationSQLBuilder.class, method = "buildLocationSearchQuery")
    @ResultMap("GeographyResult")
    List<Geography> select(Geography geography);

    @Select("select i.id, i.type, i.value, i.effectiveFrom as effectiveFromUtc, i.effectiveUntil as effectiveUntilUtc, i.createdDate as createdDateUtc, i.createdBy, i.lastModifiedDate as lastModifiedDateUtc, " +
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
    Identifier<LocationIdentifierType> getIdentifier(int id);

    @Select("select a.id, a.functionCode, a.active, a.createdDate as createdDateUtc, a.createdBy, a.lastModifiedDate as lastModifiedDateUtc, " +
          "a.lastModifiedBy from LocationFunction a where a.locationReferenceId = #{id}")
    LocationFunction getFunction(int id);

}
