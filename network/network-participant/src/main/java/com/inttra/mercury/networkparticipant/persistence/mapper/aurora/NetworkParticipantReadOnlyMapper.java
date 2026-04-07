package com.inttra.mercury.networkparticipant.persistence.mapper.aurora;

import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.Contact;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantAttribute;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.ParticipantModule;
import org.apache.ibatis.annotations.Many;
import org.apache.ibatis.annotations.One;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface NetworkParticipantReadOnlyMapper {

    @Select("SELECT id, networkParticipantId, name, value, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
            " FROM Network.ParticipantAttributes where networkParticipantId = #{npId, jdbcType=NUMERIC} and active = 1" +
            " and name = #{attName, jdbcType=VARCHAR}")
    List<NetworkParticipantAttribute> getParticipantAttributes(@Param("npId") int networkParticipantId, @Param("attName") String attributeName);

    @Select("SELECT id, networkParticipantId, name, value, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
            " FROM Network.ParticipantAttributes where networkParticipantId = #{npId, jdbcType=NUMERIC} and active = 1")
    List<NetworkParticipantAttribute> getParticipantAttributesByNetworkParticipantId(@Param("npId") int networkParticipantId);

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

        @Select("SELECT uc.inttraCompanyId FROM Network.UserCompany uc WHERE uc.userId = #{userId} AND uc.preferred = 1 LIMIT 1")
        Integer getUserPreferredCompanyId(@Param("userId") int userId);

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
            "where a.NetworkParticipantId = #{id}")
    Contact getContact(int id);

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

    @Select("select a.functionCode, a.lastModifiedDate, " +
            "a.lastModifiedBy from NetworkFunction a where a.networkParticipantId = #{id}")
    @Results(id="NetworkParticipantFunctionCodeResult", value = {
            @Result(column = "functionCode", property = "functionCode", javaType = NetworkFunctionCodeType.class),
            @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
    })
    NetworkFunction getFunction(int id);


    @Select({"select n.Id, n.inttraCompanyId, n.globalId, n.name, n.name1, n.name2, n.registered, n.headquarter, n.globalParentId, n.status, " +
            "n.createdDate, n.createdBy, n.lastModifiedDate, n.lastModifiedBy from Network.NetworkParticipant n  " +
            " inner join Network.V_NetworkParticipant_Hierarchy nphv on n.Id = nphv.childNetworkParticipantId " +
            " WHERE nphv.parentNetworkParticipantId = #{parentNetworkParticipantId}"})
    @ResultMap("NetworkParticipantResult")
    List<NetworkParticipant> getNetworkParticipantChildren(@Param("parentNetworkParticipantId") int parentNetworkParticipantId);

    @Select({"select n.Id, n.inttraCompanyId, n.globalId, n.name, n.name1, n.name2, n.registered, n.headquarter, n.globalParentId, n.status, " +
            "n.createdDate, n.createdBy, n.lastModifiedDate, n.lastModifiedBy from Network.NetworkParticipant n  " +
            " inner join Network.V_NetworkParticipant_Hierarchy nphv on n.Id = nphv.childNetworkParticipantId " +
            " WHERE nphv.parentNetworkParticipantId = #{parentNetworkParticipantId} and n.status = 'Active' "})
    @ResultMap("NetworkParticipantResult")
    List<NetworkParticipant> getActiveNetworkParticipantChildren(@Param("parentNetworkParticipantId") int parentNetworkParticipantId);

    @Select("SELECT nphv.childNetworkParticipantId FROM Network.V_NetworkParticipant_Hierarchy nphv WHERE " +
            " nphv.ParentNetworkParticipantId = #{parentNetworkParticipantId}")
    List<Integer> getChildrenNetworkParticipantIds(@Param("parentNetworkParticipantId") int parentNetworkParticipantId);
}
