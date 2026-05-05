package com.inttra.mercury.alliancepartner.persistance;

import com.inttra.mercury.alliancepartner.model.AlliancePartner;
import com.inttra.mercury.alliancepartner.model.Partnership;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Many;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.One;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.Date;
import java.util.List;

@Mapper
public interface AlliancePartnerMapper {

        @Select({
                        "<script>",
                        "SELECT DISTINCT ap.id, np.name AS alliancePartnerName, ap.alliancePartnerType, ap.networkParticipantId, ap.createdBy, ap.createdOn, ap.updatedBy, ap.updatedOn",
                        "FROM Network.AlliancePartner ap",
                        "INNER JOIN Network.NetworkParticipant np ON np.Id = ap.networkParticipantId",
                        "LEFT JOIN Address a ON a.NetworkParticipantId = np.Id AND a.type = 'Primary'",
                        "<if test='associatedCompanyId != null or associatedCompanyName != null'>",
                        "  LEFT JOIN Network.AlliancePartnerMap apm ON apm.alliancePartnerId = ap.id",
                        "  LEFT JOIN Network.NetworkParticipant associatedNp ON associatedNp.Id = apm.associatedNetworkParticipantId",
                        "</if>",
                        "WHERE 1=1",
                        "<if test='partnerCompanyId != null'>",
                        "  AND np.inttraCompanyId = #{partnerCompanyId}",
                        "</if>",
                        "<if test='associatedCompanyId != null or associatedCompanyName != null'>",
                        "  <choose>",
                        "    <when test='associatedCompanyId != null' >",
                        "      AND associatedNp.inttraCompanyId = #{associatedCompanyId}",
                        "    </when>",
                        "    <when test='associatedCompanyName != null'>",
                        "      AND LOWER(associatedNp.name) LIKE CONCAT('%', LOWER(#{associatedCompanyName}), '%')",
                        "    </when>",
                        "  </choose>",
                        "</if>",
                        "<if test='partnerCompanyName != null'>",
                        "  AND LOWER(np.name) LIKE CONCAT('%', LOWER(#{partnerCompanyName}), '%')",
                        "</if>",
                        "<if test='country != null'>",
                        "  AND LOWER(a.country) LIKE CONCAT('%', LOWER(#{country}), '%')",
                        "</if>",
                        "<if test='city != null'>",
                        "  AND LOWER(a.city) LIKE CONCAT('%', LOWER(#{city}), '%')",
                        "</if>",
                        "ORDER BY ap.id",
                        "</script>"
        })
        @Results({
                        @Result(column = "id", property = "id", id = true),
                        @Result(property = "networkParticipant", column = "networkParticipantId",
                                        one = @One(select = "getAlliancePartnerNetworkParticipant")),
                        @Result(property = "associatedNetworkParticipants", column = "id", javaType = List.class,
                                        many = @Many(select = "getassociatedNetworkParticipants"))
        })
        List<AlliancePartner> searchAlliancePartner(@Param("partnerCompanyId") Integer partnerCompanyId,
                        @Param("partnerCompanyName") String partnerCompanyName,
                        @Param("country") String country,
                        @Param("city") String city,
                        @Param("associatedCompanyId") Integer associatedCompanyId,
                        @Param("associatedCompanyName") String associatedCompanyName);

        @Select({
                        "SELECT ap.id, np.name AS alliancePartnerName, ap.alliancePartnerType, ap.networkParticipantId, ap.createdBy, ap.createdOn, ap.updatedBy, ap.updatedOn",
                        "FROM Network.AlliancePartner ap",
                        "INNER JOIN Network.NetworkParticipant np ON np.Id = ap.networkParticipantId",
                        "WHERE ap.id = #{id}"
        })
        @Results({
                        @Result(column = "id", property = "id", id = true),
                        @Result(property = "networkParticipant", column = "networkParticipantId",
                                        one = @One(select = "getAlliancePartnerNetworkParticipant")),
                        @Result(property = "associatedNetworkParticipants", column = "id", javaType = List.class,
                                        many = @Many(select = "getassociatedNetworkParticipants"))
        })
        AlliancePartner getAlliancePartner(@Param("id") Integer id);

        @Select({
                        "SELECT np.Id, np.inttraCompanyId, np.globalId, np.name, np.name1, np.name2, np.registered, np.headquarter, np.globalParentId, np.status,",
                        "np.createdDate, np.createdBy, np.lastModifiedDate, np.lastModifiedBy",
                        "FROM Network.NetworkParticipant np",
                        "WHERE np.Id = #{networkParticipantId}"
        })
        @Results({
                        @Result(column = "Id", property = "id", id = true),
                        @Result(column = "inttraCompanyId", property = "inttraCompanyId"),
                        @Result(column = "globalId", property = "globalId"),
                        @Result(column = "name", property = "name"),
                        @Result(column = "name1", property = "name1"),
                        @Result(column = "name2", property = "name2"),
                        @Result(column = "registered", property = "registered"),
                        @Result(column = "headquarter", property = "headquarter"),
                        @Result(column = "globalParentId", property = "globalParentId"),
                        @Result(property = "address", column = "Id", javaType = List.class,
                                        many = @Many(select = "getAlliancePartnerNetworkParticipantAddresses")),
                        @Result(column = "status", property = "status"),
                        @Result(column = "createdDate", property = "createdDateUtc"),
                        @Result(column = "createdBy", property = "createdBy"),
                        @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
                        @Result(column = "lastModifiedBy", property = "lastModifiedBy")
        })
        NetworkParticipant getAlliancePartnerNetworkParticipant(@Param("networkParticipantId") Integer networkParticipantId);

        @Select({
                        "SELECT np.Id, np.inttraCompanyId, np.globalId, np.name, np.name1, np.name2, np.registered, np.headquarter, np.globalParentId, np.status,",
                        "np.createdDate, np.createdBy, np.lastModifiedDate, np.lastModifiedBy",
                        "FROM Network.NetworkParticipant np",
                        "INNER JOIN Network.AlliancePartnerMap apm ON np.Id = apm.associatedNetworkParticipantId",
                        "WHERE apm.alliancePartnerId = #{alliancePartnerId}"
        })
        @Results(id = "alliancePartnerNetworkParticipantResult", value = {
                        @Result(column = "Id", property = "id", id = true),
                        @Result(column = "inttraCompanyId", property = "inttraCompanyId"),
                        @Result(column = "globalId", property = "globalId"),
                        @Result(column = "name", property = "name"),
                        @Result(column = "name1", property = "name1"),
                        @Result(column = "name2", property = "name2"),
                        @Result(column = "registered", property = "registered"),
                        @Result(column = "headquarter", property = "headquarter"),
                        @Result(column = "globalParentId", property = "globalParentId"),
                        @Result(property = "address", column = "Id", javaType = List.class,
                                        many = @Many(select = "getAlliancePartnerNetworkParticipantAddresses")),
                        @Result(column = "status", property = "status"),
                        @Result(column = "createdDate", property = "createdDateUtc"),
                        @Result(column = "createdBy", property = "createdBy"),
                        @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
                        @Result(column = "lastModifiedBy", property = "lastModifiedBy")
        })
        List<NetworkParticipant> getassociatedNetworkParticipants(@Param("alliancePartnerId") Integer alliancePartnerId);

        @Select({
                        "SELECT a.Id, a.NetworkParticipantId, a.type, a.street1, a.street2, a.street3, a.postalCode, a.city,",
                        "a.subdivision, a.country, a.latitude, a.longitude, a.geoLocationId, a.url, a.lastModifiedDate, a.lastModifiedBy",
                        "FROM Address a",
                        "WHERE a.NetworkParticipantId = #{networkParticipantId}"
        })
        @Results(id = "alliancePartnerNetworkParticipantAddressResult", value = {
                        @Result(column = "Id", property = "id", id = true),
                        @Result(column = "NetworkParticipantId", property = "networkParticipantId"),
                        @Result(column = "type", property = "type"),
                        @Result(column = "street1", property = "street1"),
                        @Result(column = "street2", property = "street2"),
                        @Result(column = "street3", property = "street3"),
                        @Result(column = "postalCode", property = "postalCode"),
                        @Result(column = "city", property = "city"),
                        @Result(column = "subdivision", property = "subdivision"),
                        @Result(column = "country", property = "country"),
                        @Result(column = "latitude", property = "latitude"),
                        @Result(column = "longitude", property = "longitude"),
                        @Result(column = "geoLocationId", property = "geoLocationId"),
                        @Result(column = "url", property = "url"),
                        @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
                        @Result(column = "lastModifiedBy", property = "lastModifiedBy")
        })
        List<Address> getAlliancePartnerNetworkParticipantAddresses(@Param("networkParticipantId") Integer networkParticipantId);

        @Insert({
                        "<script>",
                        "INSERT INTO Network.AlliancePartnerMap",
                        "(alliancePartnerId, associatedNetworkParticipantId, createdBy, createdOn)",
                        "VALUES",
                        "<foreach item='networkParticipant' collection='alliancePartner.associatedNetworkParticipants' separator=','>",
                        "(#{alliancePartnerId}, #{networkParticipant.id}, #{createdBy}, #{createdOn})",
                        "</foreach>",
                        "</script>"
        })
        void mapPartners(@Param("alliancePartnerId") Integer alliancePartnerId,
                        @Param("alliancePartner") AlliancePartner alliancePartner,
                        @Param("createdBy") String createdBy,
                        @Param("createdOn") Date createdOn);

        @Delete({
                        "DELETE FROM Network.AlliancePartnerMap",
                        "WHERE alliancePartnerId = #{alliancePartnerId}",
                        "AND associatedNetworkParticipantId = #{networkParticipantId}"
        })
        void demapPartners(@Param("alliancePartnerId") Integer alliancePartnerId,
                        @Param("networkParticipantId") Integer networkParticipantId);

        @Select({
                        "SELECT alliancePartnerId",
                        "FROM Network.AlliancePartnerMap",
                        "WHERE associatedNetworkParticipantId = #{networkParticipantId}"
        })
        List<Integer> getMappedAlliancePartnerIdsByNetworkParticipantId(
                        @Param("networkParticipantId") Integer networkParticipantId);

        @Insert("INSERT INTO Network.AlliancePartner (alliancePartnerType, networkParticipantId, createdBy, createdOn, updatedBy, updatedOn) "
                        + "VALUES (#{alliancePartnerType}, #{networkParticipant.id}, #{createdBy}, #{createdOn}, #{updatedBy}, #{updatedOn})")
        @Options(useGeneratedKeys = true, keyProperty = "id")
        void insertAlliancePartner(AlliancePartner alliancePartner);

        @Update({
                        "UPDATE Network.AlliancePartner",
                        "SET alliancePartnerType = #{alliancePartner.alliancePartnerType},",
                        "updatedBy = #{updatedBy},",
                        "updatedOn = #{updatedOn}",
                        "WHERE id = #{alliancePartnerId}"
        })
        void editAlliancePartner(@Param("alliancePartnerId") Integer alliancePartnerId,
                        @Param("alliancePartner") AlliancePartner alliancePartner,
                        @Param("updatedBy") String updatedBy,
                        @Param("updatedOn") Date updatedOn);

        @Select({
                        "SELECT ap.id, np.name AS alliancePartnerName, ap.alliancePartnerType, ap.networkParticipantId, ap.createdBy, ap.createdOn, ap.updatedBy, ap.updatedOn",
                        "FROM Network.AlliancePartner ap",
                        "INNER JOIN Network.NetworkParticipant np ON np.Id = ap.networkParticipantId",
                        "WHERE ap.networkParticipantId = #{networkParticipantId}",
                        "AND ap.alliancePartnerType = #{alliancePartnerType}"
        })
        @Results({
                        @Result(column = "id", property = "id", id = true),
                        @Result(property = "networkParticipant", column = "networkParticipantId",
                                        one = @One(select = "getAlliancePartnerNetworkParticipant")),
                        @Result(property = "associatedNetworkParticipants", column = "id", javaType = List.class,
                                        many = @Many(select = "getassociatedNetworkParticipants"))
        })
        AlliancePartner findAlliancePartnerByNetworkParticipantIdAndType(
                        @Param("networkParticipantId") Integer networkParticipantId,
                        @Param("alliancePartnerType") String alliancePartnerType);

        @Select({
                        "<script>",
                        "SELECT ap.id, np.name AS alliancePartnerName, ap.alliancePartnerType, ap.networkParticipantId, ap.createdBy, ap.createdOn, ap.updatedBy, ap.updatedOn",
                        "FROM Network.AlliancePartner ap",
                        "INNER JOIN Network.NetworkParticipant np ON np.Id = ap.networkParticipantId",
                        "<if test='alliancePartnerIds != null and alliancePartnerIds.size() > 0'>",
                        "WHERE ap.id IN",
                        "<foreach collection='alliancePartnerIds' item='id' open='(' separator=',' close=')'>",
                        "#{id}",
                        "</foreach>",
                        "</if>",
                        "ORDER BY ap.id",
                        "</script>"
        })
        @Results({
                        @Result(column = "id", property = "id", id = true),
                        @Result(property = "networkParticipant", column = "networkParticipantId",
                                        one = @One(select = "getAlliancePartnerNetworkParticipant")),
                        @Result(property = "associatedNetworkParticipants", column = "id", javaType = List.class,
                                        many = @Many(select = "getassociatedNetworkParticipants"))
        })
        List<AlliancePartner> exportAlliancePartners(@Param("alliancePartnerIds") List<Integer> alliancePartnerIds);

        @Select({
                        "<script>",
                        "SELECT np.name AS partnerName, np.inttraCompanyId AS partnerCompanyId,",
                        "ap.alliancePartnerType AS partnerType, CONCAT(np.name,' (',np.inttraCompanyId,')',' (',ap.alliancePartnerType,')') AS displayName",
                        "FROM Network.AlliancePartner ap",
                        "INNER JOIN Network.NetworkParticipant np ON ap.networkParticipantId = np.Id",
                        "INNER JOIN Network.AlliancePartnerMap apm ON apm.alliancePartnerId = ap.id",
                        "WHERE apm.associatedNetworkParticipantId = #{networkParticipantId}",
                        "UNION",
                        "SELECT np.name AS partnerName, np.inttraCompanyId AS partnerCompanyId,",
                        "'AssociatedCompany' AS partnerType, CONCAT(np.name,' (',np.inttraCompanyId,')') AS displayName",
                        "FROM Network.AlliancePartnerMap apm",
                        "INNER JOIN Network.NetworkParticipant np ON apm.associatedNetworkParticipantId = np.id",
                        "INNER JOIN Network.AlliancePartner ap ON apm.alliancePartnerId = ap.id",
                        "WHERE ap.networkParticipantId = #{networkParticipantId}",
                        "</script>"
        })
        @Results({
                        @Result(column = "partnerName", property = "partnerName"),
                        @Result(column = "partnerCompanyId", property = "partnerCompanyId"),
                        @Result(column = "partnerType", property = "partnerType"),
                        @Result(column = "displayName", property = "displayName")
        })
        List<Partnership> getPartnerships(@Param("networkParticipantId") Integer networkParticipantId);

        @Delete({
                        "DELETE FROM Network.AlliancePartnerMap",
                        "WHERE alliancePartnerId = #{alliancePartnerId}"
        })
        void demapAllPartnersByAlliancePartnerId(@Param("alliancePartnerId") Integer alliancePartnerId);
}
