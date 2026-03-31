package com.inttra.mercury.networkparticipant.persistence.mapper.aurora;

import com.inttra.mercury.globalcompany.model.GlobalCompany;
import com.inttra.mercury.integrationprofileformat.model.SubscriptionIPF;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.*;
import com.inttra.mercury.networkparticipant.model.export.NetworkParticipantDetails;
import org.apache.ibatis.annotations.*;

import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Persist Network Participant to MySQL using MyBatis
 */
public interface NetworkParticipantMapper {

    @Select({"select n.Id, n.inttraCompanyId, n.globalId, n.name, n.name1, n.name2, n.registered, n.headquarter, n.globalParentId, n.status, " +
            "n.createdDate, n.createdBy, n.lastModifiedDate, n.lastModifiedBy from NetworkParticipant n where n.Id = #{id}"})
    @Results(id = "NetworkParticipantResult", value = {
            @Result(column = "Id", property = "id", id = true),
            @Result(column = "inttraCompanyId", property = "inttraCompanyId"),
            @Result(column = "globalId", property = "globalId"),
            @Result(column = "name", property = "name"),
            @Result(column = "name1", property = "name1"),
            @Result(column = "name2", property = "name2"),
            @Result(column = "registered", property = "registered", javaType = Boolean.class),
            @Result(column = "globalParentId", property = "globalParentId"),
            @Result(column = "status", property = "status"),
            @Result(column = "createdDate", property = "createdDateUtc"),
            @Result(column = "createdBy", property = "createdBy"),
            @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
            @Result(property = "address", column = "id", javaType = List.class,
                    many = @Many(select = "getAddress")),
            @Result(property = "identifier", column = "id", javaType = List.class,
                    many = @Many(select = "getIdentifier")),
            @Result(property = "networkFunction", column = "id", javaType = List.class,
                    many = @Many(select = "getFunction")),
            @Result(property = "contact", column = "id", javaType = Contact.class,
                    one = @One(select = "getContact")),
            @Result(property = "moduleStatus", column = "id", javaType = List.class,
                    many = @Many(select = "getParticipantModule"))
    })
    NetworkParticipant selectById(int id);

    List<NetworkParticipant> selectByIds(List<Integer> ids);

    @Select({"select n.Id, n.inttraCompanyId, n.globalId, n.name, n.name1, n.name2, n.registered, n.headquarter, n.globalParentId, n.status,",
          "n.createdDate, n.createdBy, n.lastModifiedDate, n.lastModifiedBy from NetworkParticipant n where n.status = 'Active' and n.registered = 1"})
    @ResultMap("NetworkParticipantResult")
    List<NetworkParticipant> selectAllActiveParticipants();

    @Select({"select n.inttraCompanyId from NetworkParticipant n where n.status = 'Active' and n.registered = 1"})
    List<String> selectAllActiveInttraCompanyIds();

    @Select({"select n.Id, n.inttraCompanyId, n.name, n.status,n.lastModifiedDate, n.lastModifiedBy",
        "from NetworkParticipant n where n.status = 'Active' LIMIT #{limit} OFFSET #{offset}"})
    @Results(id = "NetworkParticipantResultUMS", value = {
        @Result(column = "Id", property = "id", id = true),
        @Result(column = "inttraCompanyId", property = "inttraCompanyId"),
        @Result(column = "name", property = "name"),
        @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
        @Result(column = "lastModifiedBy", property = "lastModifiedBy")
    })
    List<NetworkParticipant> selectAllActiveParticipantsForUMS(@Param("limit") int limit, @Param("offset") int offset);

    @Select({"select n.Id, n.inttraCompanyId, n.globalId, n.name, n.name1, n.name2, n.registered, n.headquarter, n.globalParentId, n.status, " +
            "n.createdDate, n.createdBy, n.lastModifiedDate, n.lastModifiedBy from NetworkParticipant n where n.inttraCompanyId = #{inttraCompanyId}"})
    @ResultMap("NetworkParticipantResult")
    NetworkParticipant selectByInttraCompanyId(@Param("inttraCompanyId") String inttraCompanyId);


    @SelectProvider(type = NetworkParticipantSQLBuilder.class, method = "buildNetworkParticipantQuery")
    @ResultMap("NetworkParticipantResult")
    List<NetworkParticipant> search(@NotNull @Param("npSearchAtt") NetworkParticipantSearchAttributes npSearchAtt);

    @SelectProvider(type = NetworkParticipantSQLBuilder.class, method = "buildNetworkParticipantQueryUMS")
    @ResultMap("NetworkParticipantResultUMS")
    List<NetworkParticipant> searchForUMS(@NotNull @Param("npSearchAtt") NetworkParticipantSearchAttributes npSearchAtt);


    @SelectProvider(type = NetworkParticipantSQLBuilder.class, method = "buildNetworkParticipantDetailQuery")
    @Results(id = "NetworkParticipantDetailResult", value = {
            @Result(column = "Id", property = "id", id = true),
            @Result(column = "inttraCompanyId", property = "inttraCompanyId"),
            @Result(column = "name", property = "name"),
            @Result(column = "headquarter", property = "headquarter"),
            @Result(column = "status", property = "status"),
            @Result(column = "createdDate", property = "createdDateUtc"),
            @Result(column = "createdBy", property = "createdBy"),
            @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
            @Result(column = "companyAddress", property = "companyAddress"),
            @Result(column = "governmentTaxID", property = "governmentTaxID"),
            @Result(column = "primaryRole", property = "primaryRole"),
            @Result(column = "companyContact", property = "companyContact"),
            @Result(column = "globalCompanyNameId", property = "globalCompanyNameId"),
            @Result(column = "globalParentCompanyNameId", property = "globalParentCompanyNameId"),
            @Result(column = "parentCompanyNameId", property = "parentCompanyNameId"),
            @Result(column = "entitlements", property = "entitlements"),
            @Result(column = "subEntitlements", property = "subEntitlements"),
            @Result(column = "participantAddOnStatus", property = "participantAddOnStatus")
    })
    List<NetworkParticipantDetails> searchDetails(@NotNull @Param("npSearchAtt") NetworkParticipantSearchAttributes npSearchAtt);


    @Select({"SELECT id, globalCompanyName, lastModifiedDate, lastModifiedBy" +
            " FROM Network.GlobalCompany WHERE id = #{id}"})
    GlobalCompany getGlobalCompany(@Param("id") int id);

    @Select({"SELECT n.Id, n.inttraCompanyId, n.name " +
            " FROM Network.NetworkParticipant n WHERE id = #{id}"})
    NetworkParticipant getGlobalParentCompany(@Param("id") int id);

    @Select({"SELECT parentNetworkParticipantId as Id, parentInttraCompanyId as inttraCompanyId, " +
            " parentCompanyname as name" +
            " FROM Network.V_NetworkParticipant_Hierarchy " +
            " WHERE childNetworkParticipantId= #{id} order by companyLevel desc limit 1 "})
    NetworkParticipant getParentCompany(@Param("id") int id);


    @SelectProvider(type = NetworkParticipantSQLBuilder.class, method = "buildNetworkParticipantQueryForTotalCount")
    int searchCount(@NotNull @Param("npSearchAtt") NetworkParticipantSearchAttributes npSearchAtt);

    @Select("select a.Id as id, a.NetworkParticipantId as networkParticipantId, a.type as type, " +
          "a.street1 as street1, a.street2 as street2, a.street3 as street3, a.postalCode as postalCode," +
          "a.city as city, a.subdivision as subdivision, a.country as country, a.latitude as latitude, " +
          "a.longitude as longitude, a.geoLocationId as geoLocationId, a.url as url, " +
            "a.lastModifiedDate as lastModifiedDateUtc, a.lastModifiedBy as lastModifiedBy from Address a " +
          "where a.NetworkParticipantId = #{id}")
    Address getAddress(int id);

    @Select("select a.Id as id, a.NetworkParticipantId as networkParticipantId, a.firstName as firstName, " +
            "a.surname as surname, a.emailAddress as emailAddress, a.primaryPhone as primaryPhone, a.mobilePhone as mobilePhone," +
            "a.fax as fax, a.position as position, a.department as department, a.preferredLanguage as preferredLanguage, " +
            "a.lastModifiedDate as lastModifiedDateUtc, a.lastModifiedBy as lastModifiedBy from ParticipantContact a " +
            "where a.NetworkParticipantId = #{networkParticipantId}")
    Contact getContact(int networkParticipantId);

    @Select("select a.Id as id, a.networkParticipantId as networkParticipantId, a.module as module, " +
            "a.migrated as migrated, a.migratedDate as migratedDate, a.lastModifiedDate as lastModifiedDateUtc, a.lastModifiedBy as lastModifiedBy " +
            "from ParticipantModuleMigration a where a.NetworkParticipantId = #{id}")
    List<ParticipantModule> getParticipantModule(int id);

    @Select("select i.type, i.effectiveFrom , i.effectiveUntil , i.value, i.lastModifiedDate , " +
          "i.lastModifiedBy from Identifier i where i.networkParticipantId = #{id}")
    @Results(id="NetworkParticipantIdentifierResult", value = {
          @Result(column = "type", property = "type", javaType = NetworkParticipantIdentifierType.class),
          @Result(column = "effectiveFrom", property = "effectiveFromUtc"),
          @Result(column = "effectiveUntil", property = "effectiveUntilUtc"),
          @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
          @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
    })
    Identifier<NetworkParticipantIdentifierType> getIdentifier(int id);

    @Select("SELECT `type`, effectiveFrom, effectiveUntil, value, lastModifiedDate, lastModifiedBy " +
            "FROM Network.Identifier where networkParticipantId = #{id} and `type` = #{type}")
    @ResultMap("NetworkParticipantIdentifierResult")
    Identifier<NetworkParticipantIdentifierType> getIdentifierByType(@Param("id") int id, @Param("type") String type);

    @Select( "SELECT COUNT(1) FROM Network.Identifier where value = #{value} and `type` = #{type}")
    int getIdentifierCount(@Param("value") String value, @Param("type") String type);

    @Select("select a.functionCode, a.lastModifiedDate, " +
          "a.lastModifiedBy from NetworkFunction a where a.networkParticipantId = #{id}")
    @Results(id="NetworkParticipantFunctionCodeResult", value = {
          @Result(column = "functionCode", property = "functionCode", javaType = NetworkFunctionCodeType.class),
          @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
          @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
    })
    NetworkFunction getFunction(int id);

    @Insert({"INSERT INTO NetworkParticipant",
            "(Id, inttraCompanyId, globalId, name, name1, name2, registered, headquarter, globalParentId, status, createdBy, lastModifiedBy) ",
    "VALUES (null, #{inttraCompanyId}, #{globalId}, #{name}, #{name1}, #{name2}, #{registered}, #{headquarter}, #{globalParentId}, #{status}, #{createdBy}, #{lastModifiedBy})"})
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(NetworkParticipant networkParticipant);

    @Insert("INSERT INTO Address (Id, networkParticipantId, type, street1, street2, street3, postalCode, " +
          "city, subdivision, country, latitude, longitude, geoLocationId, url, " +
          "lastModifiedBy) " +
          "VALUES (null, #{networkParticipantId, jdbcType=INTEGER}, #{type}, #{street1}, #{street2}, #{street3}, #{postalCode}, #{city}, #{subdivision}, #{country}, " +
          "#{latitude}, #{longitude}, #{geoLocationId}, #{url}, #{lastModifiedBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertAddress(Address address);

    @Insert("INSERT INTO ParticipantModuleMigration (Id, networkParticipantId, module, migrated, migratedDate, lastModifiedBy) " +
            "VALUES (null, #{networkParticipantId, jdbcType=INTEGER}, #{module}, #{migrated}, #{migratedDate}, #{lastModifiedBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertParticipantModule(ParticipantModule module);

    @Insert("INSERT INTO ParticipantContact (Id, networkParticipantId, firstName, surname, emailAddress, primaryPhone, mobilePhone, " +
            "fax, position, department, preferredLanguage, lastModifiedBy) " +
            "VALUES (null, #{networkParticipantId, jdbcType=INTEGER}, #{firstName}, #{surname}, #{emailAddress}, #{primaryPhone}, #{mobilePhone}, " +
            "#{fax}, #{position}, #{department}, #{preferredLanguage}, #{lastModifiedBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertContact(Contact contact);

    @Insert("INSERT INTO ParticipantContact (networkParticipantId, firstName, surname, emailAddress, primaryPhone, mobilePhone, " +
            "fax, position, department, preferredLanguage, lastModifiedBy) " +
            "VALUES (#{networkParticipantId, jdbcType=INTEGER}, #{firstName}, #{surname}, #{emailAddress}, #{primaryPhone}, #{mobilePhone}, " +
            "#{fax}, #{position}, #{department}, #{preferredLanguage}, #{lastModifiedBy}) " +
            "ON DUPLICATE KEY UPDATE firstName = #{firstName}, surname = #{surname}, emailAddress = #{emailAddress}, primaryPhone = #{primaryPhone}, " +
            "mobilePhone = #{mobilePhone}, fax = #{fax}, position = #{position}, department = #{department}, preferredLanguage = #{preferredLanguage}, " +
            "lastModifiedDate = #{lastModifiedDateUtc}, lastModifiedBy = #{lastModifiedBy} ")
    int upsertContact(Contact contact);

    @Insert({"INSERT INTO Identifier (NetworkParticipantId, type, effectiveFrom, effectiveUntil, value, lastModifiedBy) ",
          "VALUES (#{parentId}, #{type, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, #{effectiveFromUtc}, #{effectiveUntilUtc}, #{value}, #{lastModifiedBy})",
          "ON DUPLICATE KEY UPDATE value = #{value},",
            "effectiveFrom =  #{effectiveFromUtc}, effectiveUntil = #{effectiveUntilUtc},",
            "lastModifiedBy = #{lastModifiedBy}"})
    int upsertIdentifier(Identifier<NetworkParticipantIdentifierType> identifier);

    @Select("SELECT parentNetworkParticipantId " +
            "FROM V_NetworkParticipant_Hierarchy WHERE childNetworkParticipantId = #{networkParticipantId} AND companyLevel = 1 ")
    Integer getParentNetworkParticipantId(@Param("networkParticipantId") int networkParticipantId);
    @Select("SELECT  parentNetworkParticipantId, parentInttraCompanyId, childNetworkParticipantId, childInttraCompanyId, companyLevel " +
            "FROM V_NetworkParticipant_Hierarchy WHERE childInttraCompanyId = #{inttraCompanyId} AND  companyLevel = #{companyLevel}")
    ParticipantHierarchy getParticipantHierarchy(@Param("inttraCompanyId") int inttraCompanyId, @Param("companyLevel") int companyLevel);

    @Select("SELECT parentNetworkParticipantId, parentInttraCompanyId, childNetworkParticipantId, childInttraCompanyId, companyLevel " +
            "FROM V_NetworkParticipant_Hierarchy WHERE childInttraCompanyId = #{inttraParentCompany} ")
    List<ParticipantHierarchy> getAllParents(@Param("inttraParentCompany") int inttraParentCompany);

    @Select("select COMPANY_ID as parentInttraCompanyId, PREDECESSOR_COMPANY_ID as childInttraCompanyId, COMPANY_LEVEL as companyLevel " +
            "from COMPANY_PREDECESSOR  where COMPANY_ID = #{inttraCompanyId}")
    List<ParticipantHierarchy> getAllChildren(@Param("inttraCompanyId") Integer inttraCompanyId);

    @Select("SELECT parentNetworkParticipantId, parentInttraCompanyId, childNetworkParticipantId, childInttraCompanyId, companyLevel " +
            "FROM V_NetworkParticipant_Hierarchy WHERE parentNetworkParticipantId = #{parentNetworkParticipantId}")
    List<ParticipantHierarchy> getAllChildrenByNetworkParticipantId(@Param("parentNetworkParticipantId") int parentNetworkParticipantId);


    @Insert("INSERT INTO COMPANY_PREDECESSOR (COMPANY_ID, PREDECESSOR_COMPANY_ID, COMPANY_LEVEL) " +
            "VALUES (#{inttraParentCompany}, #{inttraCompany}, #{companyLevel})")
    int insertParent(@Param("inttraParentCompany") int inttraParentCompany, @Param("inttraCompany") int inttraCompany, @Param("companyLevel") int companyLevel);

    @Delete("DELETE FROM COMPANY_PREDECESSOR " +
            "WHERE PREDECESSOR_COMPANY_ID = #{inttraCompany} AND COMPANY_LEVEL = #{companyLevel} ")
    int removeParent(@Param("inttraCompany") int inttraCompany, @Param("companyLevel") int companyLevel);

    @Select("SELECT cp.COMPANY_ID FROM COMPANY_PREDECESSOR cp " +
            "WHERE cp.PREDECESSOR_COMPANY_ID = #{inttraCompany} AND cp.COMPANY_LEVEL = #{companyLevel}")
    int getImmediateParent(@Param("inttraCompany") int inttraCompany, @Param("companyLevel") int companyLevel);


    @Update({"UPDATE NetworkParticipant SET globalParentId = #{globalNetworkParticipantId}, lastModifiedDate = CURRENT_TIMESTAMP " +
            "WHERE Id = #{networkParticipantId}"})
    int updateGlobalParent(@Param("networkParticipantId") int networkParticipantId, @Param("globalNetworkParticipantId") Integer globalNetworkParticipantId);

    @Insert({"INSERT INTO ParticipantModuleMigration (id, networkParticipantId, module, migrated, migratedDate, lastModifiedBy) ",
            "VALUES (#{id}, #{networkParticipantId, jdbcType=INTEGER}, #{module}, #{migrated}, #{migratedDate}, #{lastModifiedBy})",
            "ON DUPLICATE KEY UPDATE module = #{module}, lastModifiedBy = #{lastModifiedBy}, lastModifiedDate = #{lastModifiedDateUtc}"})
    int upsertParticipantModule(ParticipantModule participantModule);

    @Insert({"INSERT INTO NetworkFunction (networkParticipantId, functionCode, lastModifiedBy)",
          "VALUES (#{networkParticipantId}, #{functionCode, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, #{lastModifiedBy})"})
    int insertNetworkFunction(NetworkFunction networkFunction);

    @Insert({"INSERT INTO NetworkFunction (networkParticipantId, functionCode, active, lastModifiedDate, lastModifiedBy)",
        "VALUES (#{networkParticipantId}, #{functionCode, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, #{active}, NOW(), #{lastModifiedBy})"})
    int insertNetworkFunctionFromAPI(NetworkFunctionIdentifierUpdate networkFunction);

    @Update({"UPDATE NetworkParticipant SET globalId = #{globalId},",
          "name = #{name}, name1 = #{name1}, name2 = #{name2},",
          "registered = #{registered}, headquarter = #{headquarter}, globalParentId = #{globalParentId}, status = #{status},",
          "lastModifiedDate = #{lastModifiedDateUtc}, lastModifiedBy = #{lastModifiedBy}",
          "WHERE Id = #{id}"})
    int update(NetworkParticipant networkParticipant);

    @Update({"UPDATE NetworkParticipant SET name = #{name}, " +
            "name1 = #{name1}, name2 = #{name2}, lastModifiedDate = #{lastModifiedDateUtc}, " +
            "lastModifiedBy = #{lastModifiedBy} WHERE Id = #{id}"})
    int updateCompanyName(NetworkParticipant networkParticipant);


    @Update("UPDATE Address SET Id = #{id}, NetworkParticipantId = #{networkParticipantId}, type = #{type}, " +
          "street1 = #{street1}, street2 = #{street2}, street3 = #{street3}, postalCode = #{postalCode}, " +
          "city = #{city}, subdivision = #{subdivision}, country = #{country}, latitude = #{latitude}, longitude = #{longitude}, " +
          "geoLocationId = #{geoLocationId}, url = #{url}, lastModifiedDate = #{lastModifiedDateUtc}, lastModifiedBy = #{lastModifiedBy} " +
          "WHERE Id = #{id}")
    int updateAddress(Address address);

    @Update("UPDATE Address SET " +
            "street1 = #{street1}, street2 = #{street2}, street3 = #{street3}, postalCode = #{postalCode}, " +
            "city = #{city}, subdivision = #{subdivision}, country = #{country}, " +
            "geoLocationId = #{geoLocationId}, lastModifiedDate = #{lastModifiedDateUtc}, lastModifiedBy = #{lastModifiedBy} " +
            "WHERE Id = #{id}")
    int updateCompanyAddress(Address address);

    @Update("UPDATE ParticipantContact SET Id = #{id}, NetworkParticipantId = #{networkParticipantId}, firstName = #{firstName}, " +
            "surname = #{surname}, emailAddress = #{emailAddress}, primaryPhone = #{primaryPhone}, mobilePhone = #{mobilePhone}, " +
            "fax = #{fax}, position = #{position}, department = #{department}, preferredLanguage = #{preferredLanguage}, " +
            "lastModifiedDate = #{lastModifiedDateUtc}, lastModifiedBy = #{lastModifiedBy} " +
            "WHERE Id = #{id}")
    int updateContact(Contact contact);

    @Insert({"INSERT INTO NetworkFunction (networkParticipantId, functionCode, active, lastModifiedDate, lastModifiedBy)",
            "VALUES (#{networkParticipantId}, #{functionCode}, 1, NOW(), #{lastModifiedBy})",
            "ON DUPLICATE KEY UPDATE active = 1, lastModifiedDate = NOW(), lastModifiedBy = #{lastModifiedBy}"})
    void upsertNetworkFunction(NetworkFunction networkFunction);


    @Update({"UPDATE ParticipantModuleMigration SET migrated = #{migrated}, lastModifiedDate = #{lastModifiedDateUtc} " +
            "WHERE Id = #{id}" })
    int updateParticipantModule(ParticipantModule participantModule);

    @Delete("DELETE FROM NetworkParticipant " +
          "WHERE Id = #{id}")
    int delete(int id);

    @Delete("DELETE FROM Address " +
          "WHERE networkParticipantId = #{id}")
    int deleteAddress(int id);

    @Delete("DELETE FROM ParticipantContact " +
            "WHERE networkParticipantId = #{id}")
    int deleteContact(int id);

    @Delete("DELETE FROM Identifier " +
          "WHERE networkParticipantId = #{id}")
    int deleteIdentifiers(int id);

    @Delete("DELETE FROM NetworkFunction " +
          "WHERE networkParticipantId = #{id}")
    int deleteNetworkFunction(int id);

    @Delete("DELETE FROM NetworkFunction " +
        "WHERE networkParticipantId = #{id} and functionCode = #{functionCode}")
    int deleteNetworkFunctionFromAPI(@Param("id") int id, @Param("functionCode") String functionCode);

    @Delete("DELETE FROM ParticipantModuleMigration " +
            "WHERE networkParticipantId = #{id}")
    int deleteParticipantModule(int id);

    @Delete("DELETE FROM Connections " +
            "WHERE sourceNetworkParticipantId = #{id}")
    void deleteConnections(int id);

    @Delete("DELETE FROM Entitlement " +
            "WHERE networkParticipantId = #{id}")
    void deleteEntitlements(int id);

    @Delete("DELETE FROM ParticipantPartnerships " +
            "WHERE sourceParticipantId = #{id}")
    void deleteSourcePartnerships(int id);

    @Delete("DELETE FROM ParticipantPartnerships " +
            "WHERE targetParticipantId = #{id}")
    void deleteTargetPartnerships(int id);

    @Delete("DELETE FROM ParticipantModuleMigration " +
            "WHERE Id = #{id}")
    int deleteParticipantModuleById(int id);

    @Select("select name from Network.`Language` where ISO6391Code = #{languagecode} ")
    String getLanguageName(@Param("languagecode") String languagecode);

    @Select("select r.globalCompanyName as globalCompanyName,r.volumeSegment,r.segmentType as segmentType,r.confCC as earnedPoints,r.currentTier as currentTier," +
            "r.volumeGapForNextTier as volumeGapForNextTier,r.nextTier as nextTier,r.benifitsLink as benifitsLink," +
            "r.lastCalculatedDate as lastCalculatedDate from Rewards r right join NetworkParticipant n on " +
            "(r.globalCompanyId = n.globalId or r.globalCompanyId = n.inttracompanyId) where n.inttracompanyId = #{inttraCompanyId}")
    Reward getReward(String inttraCompanyId);

    @Update({"UPDATE NetworkParticipant SET globalId = #{globalId},",
            "lastModifiedDate = #{lastModifiedDateUtc}, lastModifiedBy = #{lastModifiedBy}",
            "WHERE Id = #{id}"})
    int updateGlobalId(NetworkParticipant networkParticipant);


    @Insert("INSERT INTO Network.ParticipantAttributes (id, networkParticipantId, name, value, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy) " +
            " VALUES(null, #{npAttr.networkParticipantId, jdbcType=NUMERIC} , #{npAttr.name, jdbcType=VARCHAR}, #{npAttr.value, jdbcType=VARCHAR}, " +
            " #{npAttr.active, jdbcType=BIT}, CURRENT_TIMESTAMP, #{npAttr.createdBy, jdbcType=VARCHAR}, CURRENT_TIMESTAMP, #{npAttr.lastModifiedBy, jdbcType=VARCHAR})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int addParticipantAttribute(@Param("npAttr") NetworkParticipantAttribute networkParticipantAttribute);

    @Update("UPDATE Network.ParticipantAttributes SET " +
            " value = #{npAttr.value, jdbcType=VARCHAR}, active = #{npAttr.active, jdbcType=BIT}, " +
            " lastModifiedDate = CURRENT_TIMESTAMP, lastModifiedBy = #{npAttr.lastModifiedBy, jdbcType=VARCHAR} WHERE id = #{npAttr.id, jdbcType=NUMERIC} ")
    void updateParticipantAttribute(@Param("npAttr") NetworkParticipantAttribute networkParticipantAttribute);


    @Delete("DELETE FROM Network.ParticipantAttributes WHERE id = #{participantAttributeId, jdbcType=NUMERIC} ")
    void deleteParticipantAttribute(@Param("participantAttributeId") int participantAttributeId);

    @Delete({"<script>",
                "DELETE FROM Network.ParticipantAttributes WHERE id in ",
                    "<foreach item='attId' collection='pAttributeList' open='(' separator=' ,' close=')'>",
                        "#{attId, jdbcType=NUMERIC}",
                    "</foreach>",
            "</script>"
    })
    void deleteParticipantAttributes(@Param("pAttributeList") List<Integer> participantAttributeList);

    @Select("SELECT id, networkParticipantId, name, value, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
            " FROM Network.ParticipantAttributes where id = #{participantAttributeId, jdbcType=NUMERIC} ")
    NetworkParticipantAttribute getParticipantAttributeById(@Param("participantAttributeId") int participantAttributeId);

    @Select("SELECT COUNT(1) FROM Network.NetworkParticipant np WHERE np.Id = #{networkParticipantId, jdbcType=NUMERIC} " +
            " and np.status = 'Active'")
    int getNetworkParticipantCountById(@Param("networkParticipantId") int networkParticipantId);

    @Select("SELECT COUNT(1) FROM Network.NetworkParticipant np WHERE np.inttraCompanyId = #{inttraCompanyId, jdbcType=VARCHAR} " +
            " and np.status = 'Active'")
    int getNetworkParticipantCountByInttraCompanyId(@Param("inttraCompanyId") String inttraCompanyId);

    @Select("SELECT id, networkParticipantId, name, value, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
            " FROM Network.ParticipantAttributes where networkParticipantId = #{npId, jdbcType=NUMERIC} and active = 1" +
            " and name = #{attName, jdbcType=VARCHAR}")
    List<NetworkParticipantAttribute> getParticipantAttributes(@Param("npId") int networkParticipantId, @Param("attName") String attributeName);

    @Select("SELECT ipf.Id integrationProfileFormatId, ipf.integrationProfileId , ipf.formatId , ipf.transformerName," +
            " ip.name AS integrationProfileName, f.description AS formatDescription," +
            " (SELECT ipa.value FROM Network.IntegrationProfileAttribute ipa " +
            " WHERE ipa.integrationProfileId = ip.Id AND ipa.integrationProfileAttrTypeCode = 'ediId' LIMIT 1) AS ediId," +
            " (SELECT ipa2.value FROM Network.IntegrationProfileAttribute ipa2 " +
            " WHERE ipa2.integrationProfileId = ip.Id AND ipa2.integrationProfileAttrTypeCode = 'mftId' LIMIT 1) AS mftId" +
            " FROM Network.IntegrationProfileFormat ipf  " +
            " INNER JOIN Network.IntegrationProfile ip ON ipf.integrationProfileId  = ip.Id AND ip.status = 'Active'" +
            " INNER JOIN Network.Format f ON ipf.formatId = f.Id AND f.active = true" +
            " WHERE ipf.Id = #{ipfId, jdbcType=VARCHAR}")
    @Results(id="SubscriptionIPFIDResult", value = {
            @Result(property = "integrationProfileFormatId", column = "integrationProfileFormatId"),
            @Result(property = "formatDescription", column = "formatDescription"),
            @Result(property = "transformerName", column = "transformerName"),
            @Result(property = "ediId", column = "ediId"),
            @Result(property = "mftId", column = "mftId"),
    })
    SubscriptionIPF getSubscriptionIPF(@Param("ipfId")String ipfId);

    @Update("UPDATE ParticipantContact SET  NetworkParticipantId = #{contact.networkParticipantId}, firstName = #{contact.firstName}, " +
            "surname = #{contact.surname}, emailAddress = #{contact.emailAddress}, primaryPhone = #{contact.primaryPhone}, " +
            "fax = #{contact.fax} ,lastModifiedDate = CURRENT_TIMESTAMP, lastModifiedBy = #{contact.lastModifiedBy} "+
            "where networkParticipantId = #{contact.networkParticipantId}")
    int updateCompanyContact(@Param("contact") Contact contact);

    @Select("SELECT networkParticipantId, functionCode, active, lastModifiedDate, lastModifiedBy FROM NetworkFunction WHERE networkParticipantId = #{networkParticipantId}")
    List<NetworkFunctionIdentifierUpdate> getAllNetworkFunctionsById(int networkParticipantId);

    @Update("UPDATE NetworkFunction SET " +
        "active = #{active}, lastModifiedDate = #{lastModifiedDateUtc}, lastModifiedBy = #{lastModifiedBy} " +
        "WHERE networkParticipantId = #{networkParticipantId} AND functionCode = #{functionCode, typeHandler=org.apache.ibatis.type.EnumTypeHandler}")
    int updateNetworkFunction(NetworkFunctionIdentifierUpdate networkFunction);

    @Select("SELECT  childInttraCompanyId " +
            "FROM V_NetworkParticipant_Hierarchy WHERE parentInttraCompanyId = #{id} and companyLevel =1")
    List<Integer> getfirstLevelChildren(int id);
}
