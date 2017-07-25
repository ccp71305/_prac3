package com.inttra.mercury.networkparticipant.persistence.mapper.aurora;

import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.*;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * Persist Network Participant to MySQL using MyBatis
 */
public interface NetworkParticipantMapper {

    @Select("select n.Id, n.type, n.globalId, n.name, n.name1, n.name2, n.status, n.statusDate, n.statusBy, " +
          "n.createdDate, n.createdBy, n.lastModifiedDate, n.lastModifiedBy from NetworkParticipant n where n.id = #{id}")
    @Results(id="NetworkParticipantResult", value = {
          @Result(column = "id", property = "id", id = true),
          @Result(column = "type", property = "type"),
          @Result(column = "globalId", property = "globalId"),
          @Result(column = "name", property = "name"),
          @Result(column = "name1", property = "name1"),
          @Result(column = "name2", property = "name2"),
          @Result(column = "status", property = "status"),
          @Result(column = "statusDate", property = "statusDateUtc"),
          @Result(column = "statusBy", property = "statusBy"),
          @Result(column = "createdDate", property = "createdDateUtc"),
          @Result(column = "createdBy", property = "createdBy"),
          @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
          @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
          @Result(property = "address", column = "id", javaType = List.class,
                many = @Many(select = "getAddress")),
          @Result(property = "identifier", column = "id", javaType = List.class,
                many = @Many(select = "getIdentifier")),
          @Result(property = "networkFunction", column = "id", javaType = List.class,
                many = @Many(select = "getFunction"))
    })
    NetworkParticipant selectById(int id);

    @Select("select n.Id, n.type, n.globalId, n.name, n.name1, n.name2, n.status, n.statusDate, n.statusBy, " +
          "n.createdDate, n.createdBy, n.lastModifiedDate, n.lastModifiedBy from NetworkParticipant n")
    @ResultMap("NetworkParticipantResult")
    List<NetworkParticipant> selectAll();

    @SelectProvider(type = NetworkParticipantSQLBuilder.class, method = "buildNetworkParticipantSearchQuery")
    @ResultMap("NetworkParticipantResult")
    List<NetworkParticipant> select(NetworkParticipant networkParticipant);

    @Select("select a.Id as id, a.NetworkParticipantId as networkParticipantId, a.type as type, " +
          "a.street1 as street1, a.street2 as street2, a.street3 as street3, a.street4 as street4," +
          "a.city as city, a.subdivision as subdivision, a.country as country, a.latitude as latitude, " +
          "a.longitude as longitude, a.geoLocationId as geoLocationId, a.url as url, a.createdDate as createdDateUtc, " +
          "a.createdBy as createdBy, a.lastModifiedDate as lastModifiedDateUtc, a.lastModifiedBy as lastModifiedBy from Address a " +
          "where a.NetworkParticipantId = #{id}")
    Address getAddress(int id);

    @Select("select i.id, i.type, i.effectiveFrom as effectiveFromUtc, i.effectiveUntil as effectiveUntilUtc, i.value, i.createdDate as createdDateUtc, i.createdBy, i.lastModifiedDate as lastModifiedDateUtc, " +
          "i.lastModifiedBy from Identifier i where i.networkParticipantId = #{id}")
    @Results(id="NetworkParticipantIdentifierResult", value = {
          @Result(column = "Id", property = "id", id = true),
          @Result(column = "type", property = "type", javaType = NetworkParticipantIdentifierType.class),
          @Result(column = "effectiveFrom", property = "effectiveFromUtc"),
          @Result(column = "effectiveUntil", property = "effectiveUntilUtc"),
          @Result(column = "createdDate", property = "createdDateUtc"),
          @Result(column = "createdBy", property = "createdBy"),
          @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
          @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
    })
    Identifier<NetworkParticipantIdentifierType> getIdentifier(int id);

    @Select("select a.id, a.functionCode, a.createdDate as createdDateUtc, a.createdBy, a.lastModifiedDate as lastModifiedDateUtc, " +
          "a.lastModifiedBy from NetworkFunction a where a.networkParticipantId = #{id}")
    @Results(id="NetworkParticipantFunctionCodeResult", value = {
          @Result(column = "Id", property = "id", id = true),
          @Result(column = "functionCode", property = "functionCode", javaType = NetworkFunctionCodeType.class),
          @Result(column = "createdDate", property = "createdDateUtc"),
          @Result(column = "createdBy", property = "createdBy"),
          @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
          @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
    })
    NetworkFunction getFunction(int id);

    @Insert("INSERT INTO `Network`.`NetworkParticipant` (`Id`, `type`, `globalId`, `name`, `name1`, `name2`, " + 
          "`status`, `statusDate`, `statusBy`, `createdBy`, `lastModifiedBy`) " +
    "VALUES (null, #{type}, #{globalId}, #{name}, #{name1}, #{name2}, #{status}, " +
          "#{statusDateUtc}, #{statusBy}, #{createdBy}, #{lastModifiedBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(NetworkParticipant networkParticipant);

    @Insert("INSERT INTO `Network`.`Address` (`Id`, `networkParticipantId`, `type`, `street1`, `street2`, `street3`, `street4`, " +
          "`city`, `subdivision`, `country`, `latitude`, `longitude`, `geoLocationId`, `url`, " +
          "`createdBy`, `lastModifiedBy`) " +
          "VALUES (null, #{networkParticipantId, jdbcType=INTEGER}, #{type}, #{street1}, #{street2}, #{street3}, #{street4}, #{city}, #{subdivision}, #{country}, " +
          "#{latitude}, #{longitude}, #{geoLocationId}, #{url}, #{createdBy}, #{lastModifiedBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertAddress(Address address);

    @Insert("INSERT INTO `Network`.`Identifier` (`Id`, `NetworkParticipantId`, `type`, `effectiveFrom`, `effectiveUntil`, `value`, " +
          "`createdBy`, `lastModifiedBy`) " +
          "VALUES (null, #{parentId}, #{type, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, #{effectiveFromUtc}, #{effectiveUntilUtc}, #{value}, " +
          "#{createdBy}, #{lastModifiedBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertIdentifiers(Identifier<NetworkParticipantIdentifierType> identifier);

    @Insert("INSERT INTO `Network`.`NetworkFunction` (`Id`, `networkParticipantId`, `functionCode`, " +
          "`createdBy`, `lastModifiedBy`) " +
          "VALUES (null, #{networkParticipantId}, #{functionCode, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, #{createdBy}, #{lastModifiedBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertNetworkFunction(NetworkFunction networkFunction);

    @Update("UPDATE `Network`.`NetworkParticipant` SET `type` = #{type}, `globalId` = #{globalId}, " +
          "`name` = #{name}, `name1` = #{name1}, `name2` = #{name2}, " +
          "`status` = #{status}, `statusDate` = #{statusDateUtc}, `statusBy` = #{statusBy}, " +
          "`lastModifiedDate` = #{lastModifiedDateUtc}, `lastModifiedBy` = #{lastModifiedBy} " +
          "WHERE `Id` = #{id}")
    int update(NetworkParticipant networkParticipant);

    @Update("UPDATE `Network`.`Address` SET `Id` = #{id}, `NetworkParticipantId` = #{networkParticipantId}, `type` = #{type}, " +
          "`street1` = #{street1}, `street2` = #{street2}, `street3` = #{street3}, `street4` = #{street4}, " +
          "`city` = #{city}, `subdivision` = #{subdivision}, `country` = #{country}, `latitude` = #{latitude}, `longitude` = #{longitude}, " +
          "`geoLocationId` = #{geoLocationId}, `url` = #{url}, `lastModifiedDate` = #{lastModifiedDateUtc}, `lastModifiedBy` = #{lastModifiedBy} " +
          "WHERE `Id` = #{id}")
    int updateAddress(Address address);

    @Update("UPDATE `Network`.`Identifier` SET `Id` = #{id}, `NetworkParticipantId` = #{parentId}, `type` = #{type, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, " +
          "`effectiveFrom` = #{effectiveFromUtc}, `effectiveUntil` = #{effectiveUntilUtc}, `value` = #{value}, `lastModifiedDate` = #{lastModifiedDateUtc}, `lastModifiedBy` = #{lastModifiedBy} " +
          "WHERE `Id` = #{id}")
    int updateIdentifiers(Identifier<NetworkParticipantIdentifierType> identifier);

    @Update("UPDATE `Network`.`NetworkFunction` SET `functionCode` = #{functionCode, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, " +
          "`lastModifiedDate` = NOW(), `lastModifiedBy` = #{lastModifiedBy} " +
          "WHERE `Id` = #{id}")
    int updateNetworkFunction(NetworkFunction networkFunction);

    @Delete("DELETE FROM `Network`.`NetworkParticipant` " +
          "WHERE Id = #{id}")
    int delete(int id);

    @Delete("DELETE FROM `Network`.`Address` " +
          "WHERE networkParticipantId = #{id}")
    int deleteAddress(int id);

    @Delete("DELETE FROM `Network`.`Identifier` " +
          "WHERE networkParticipantId = #{id}")
    int deleteIdentifiers(int id);

    @Delete("DELETE FROM `Network`.`NetworkFunction` " +
          "WHERE networkParticipantId = #{id}")
    int deleteNetworkFunction(int id);
}
