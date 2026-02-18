package com.inttra.mercury.participantaddon.persistence;

import com.inttra.mercury.participantaddon.model.ParticipantAddOnType;

import com.inttra.mercury.participantaddon.model.ParticipantAddOnAttribute;

import com.inttra.mercury.participantaddon.model.ParticipantAddOn;
import com.inttra.mercury.participantaddon.model.ParticipantAddOnTypeAttribute;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Results;

@Mapper
public interface ParticipantAddOnsMapper {
    @Insert("INSERT INTO Network.ParticipantAddOns (id,addOnTypeId, networkParticipantId, status, createdDate, createdBy, lastModifiedDate, lastModifiedBy) "
            +
            "VALUES (null, #{addOnTypeId}, #{networkParticipantId}, #{status}, #{createdDate}, #{createdBy}, #{lastModifiedDate}, #{lastModifiedBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertParticipantAddOn(ParticipantAddOn participantAddOn);

    @Update("UPDATE Network.ParticipantAddOns SET addOnTypeId=#{addOnTypeId}, networkParticipantId=#{networkParticipantId}, status=#{status},lastModifiedDate=#{lastModifiedDate}, lastModifiedBy=#{lastModifiedBy} WHERE id=#{id}")
    int updateParticipantAddOn(ParticipantAddOn participantAddOn);

    @Insert("INSERT INTO Network.ParticipantAddOnAttribute (id,addOnId, addOnAttributeType, value, createdDate, createdBy, lastModifiedDate, lastModifiedBy) "
            +
            "VALUES (null, #{addOnId}, #{addOnAttributeType}, #{value}, #{createdDate}, #{createdBy}, #{lastModifiedDate}, #{lastModifiedBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertParticipantAddOnAttribute(ParticipantAddOnAttribute attribute);

    @Select("SELECT * FROM Network.ParticipantAddOnType WHERE addOnType = #{addOnType}")
    ParticipantAddOnType getByAddOnType(@Param("addOnType") String addOnType);

    @Select("SELECT pa.id, pa.addOnTypeId as addOnTypeId, pat.addOnType as addOnType, pa.networkParticipantId as networkParticipantId, pa.status as status, pa.createdDate as createdDate, pa.createdBy as createdBy, pa.lastModifiedDate as lastModifiedDate, pa.lastModifiedBy as lastModifiedBy "
            + "FROM Network.ParticipantAddOns pa "
            + "INNER JOIN Network.ParticipantAddOnType pat ON pa.addOnTypeId = pat.id "
            + "WHERE pa.addOnTypeId = #{addOnTypeId} AND pa.networkParticipantId = #{networkParticipantId}")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "addOnTypeId", column = "addOnTypeId"),
            @Result(property = "addOnType", column = "addOnType"),
            @Result(property = "networkParticipantId", column = "networkParticipantId"),
            @Result(property = "status", column = "status"),
            @Result(property = "createdDate", column = "createdDate"),
            @Result(property = "createdBy", column = "createdBy"),
            @Result(property = "lastModifiedDate", column = "lastModifiedDate"),
            @Result(property = "lastModifiedBy", column = "lastModifiedBy")
    })
    ParticipantAddOn findByNetworkParticipantIdAndAddOnType(@Param("networkParticipantId") Integer networkParticipantId,
            @Param("addOnTypeId") Integer addOnTypeId);

    @Select("SELECT id, addOnId, addOnAttributeType, value, createdDate, createdBy, lastModifiedDate, lastModifiedBy FROM Network.ParticipantAddOnAttribute WHERE addOnId = #{addOnId}")
    List<ParticipantAddOnAttribute> findAttributesByAddOnId(@Param("addOnId") Integer addOnId);

    @Select("SELECT id, addOnId, addOnAttributeType, value, createdDate, createdBy, lastModifiedDate, lastModifiedBy FROM Network.ParticipantAddOnAttribute WHERE addOnId = #{addOnId} AND addOnAttributeType = #{addOnAttributeType}")
    ParticipantAddOnAttribute findAttributeByAddOnIdAndType(@Param("addOnId") Integer addOnId, @Param("addOnAttributeType") String addOnAttributeType);

    @Update("UPDATE Network.ParticipantAddOnAttribute SET value=#{value}, lastModifiedDate=#{lastModifiedDate}, lastModifiedBy=#{lastModifiedBy} WHERE id=#{id}")
    int updateParticipantAddOnAttribute(ParticipantAddOnAttribute attribute);
    
    @Select("SELECT pa.id, pa.addOnTypeId as addOnTypeId, pat.addOnType as addOnType, pa.networkParticipantId as networkParticipantId, pa.status as status, pa.createdDate as createdDate, pa.createdBy as createdBy, pa.lastModifiedDate as lastModifiedDate, pa.lastModifiedBy as lastModifiedBy "
            + "FROM Network.ParticipantAddOns pa "
            + "INNER JOIN Network.ParticipantAddOnType pat ON pa.addOnTypeId = pat.id "
            + "WHERE pa.networkParticipantId = #{networkParticipantId}")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "addOnTypeId", column = "addOnTypeId"),
            @Result(property = "addOnType", column = "addOnType"),
            @Result(property = "networkParticipantId", column = "networkParticipantId"),
            @Result(property = "status", column = "status"),
            @Result(property = "createdDate", column = "createdDate"),
            @Result(property = "createdBy", column = "createdBy"),
            @Result(property = "lastModifiedDate", column = "lastModifiedDate"),
            @Result(property = "lastModifiedBy", column = "lastModifiedBy")
    })
    List<ParticipantAddOn> findByNetworkParticipantId(@Param("networkParticipantId") Integer networkParticipantId);

    @Delete("DELETE FROM Network.ParticipantAddOns WHERE networkParticipantId = #{networkParticipantId} AND id = #{addOnId}")
    void deleteByNetworkParticipantIdAndAddOnId(@Param("networkParticipantId") Integer networkParticipantId, @Param("addOnId") Integer addOnId);

    @Delete("DELETE FROM Network.ParticipantAddOnAttribute WHERE addOnId = #{addOnId}")
    void deleteParticipantAddOnAttributeByAddOnId(@Param("addOnId") Integer addOnId);

    @Select("SELECT pa.id, pa.addOnTypeId as addOnTypeId, pat.addOnType as addOnType, pa.networkParticipantId as networkParticipantId, pa.status as status, pa.createdDate as createdDate, pa.createdBy as createdBy, pa.lastModifiedDate as lastModifiedDate, pa.lastModifiedBy as lastModifiedBy "
            + "FROM Network.ParticipantAddOns pa "
            + "INNER JOIN Network.ParticipantAddOnType pat ON pa.addOnTypeId = pat.id "
            + "WHERE pa.id = #{addOnId}")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "addOnTypeId", column = "addOnTypeId"),
            @Result(property = "addOnType", column = "addOnType"),
            @Result(property = "networkParticipantId", column = "networkParticipantId"),
            @Result(property = "status", column = "status"),
            @Result(property = "createdDate", column = "createdDate"),
            @Result(property = "createdBy", column = "createdBy"),
            @Result(property = "lastModifiedDate", column = "lastModifiedDate"),
            @Result(property = "lastModifiedBy", column = "lastModifiedBy")
    })
    ParticipantAddOn findAddOnByAddOnId(@Param("addOnId") Integer addOnId);

    // Methods for ParticipantAddOnTypeAttributes
    @Select("SELECT id, addOnTypeId, addOnTypeAttribute, value, createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
            "FROM Network.ParticipantAddOnTypeAttributes " +
            "WHERE addOnTypeId = (SELECT id FROM Network.ParticipantAddOnType WHERE addOnType = #{addOnType})")
    List<ParticipantAddOnTypeAttribute> findAddOnTypeAttributesByAddOnType(@Param("addOnType") String addOnType);

    @Insert("INSERT INTO Network.ParticipantAddOnTypeAttributes (id, addOnTypeId, addOnTypeAttribute, value, createdDate, createdBy, lastModifiedDate, lastModifiedBy) " +
            "VALUES (null, #{addOnTypeId}, #{addOnTypeAttribute}, #{value}, #{createdDate}, #{createdBy}, #{lastModifiedDate}, #{lastModifiedBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertParticipantAddOnTypeAttribute(ParticipantAddOnTypeAttribute attribute);

    @Select("SELECT id, addOnTypeId, addOnTypeAttribute, value, createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
            "FROM Network.ParticipantAddOnTypeAttributes WHERE id = #{id}")
    ParticipantAddOnTypeAttribute findParticipantAddOnTypeAttributeById(@Param("id") Integer id);

    @Delete("DELETE FROM Network.ParticipantAddOnTypeAttributes WHERE id = #{id}")
    void deleteParticipantAddOnTypeAttribute(@Param("id") Integer id);
}
