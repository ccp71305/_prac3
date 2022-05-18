package com.inttra.mercury.partnerships.persistence.mapper;

import com.inttra.mercury.partnerships.model.Partnership;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface PartnershipMapper {

    @Results(id = "PartnershipResult", value = {
            @Result(property = "sourceNetworkParticipantId", column = "sourceParticipantId"),
            @Result(property = "targetNetworkParticipantId", column = "targetParticipantId")
    })
    @Select("select pp.sourceParticipantId, pp.targetParticipantId from ParticipantPartnerships pp " +
            "WHERE sourceParticipantId = #{sourceParticipantId}")
    List<Partnership> select(Integer sourceParticipantId);

    @Results(id = "PartnershipDetail", value = {
            @Result(property = "sourceNetworkParticipantId", column = "sourceParticipantId"),
            @Result(property = "targetNetworkParticipantId", column = "targetParticipantId"),
            @Result(property = "lastModifiedBy", column = "lastModifiedBy"),
            @Result(property = "lastModifiedDateUtc", column = "lastModifiedDate")
    })
    @Select("select pp.sourceParticipantId, pp.targetParticipantId, pp.lastModifiedDate, pp.lastModifiedBy from ParticipantPartnerships pp " +
            "WHERE sourceParticipantId = #{sourceParticipantId}")
    List<Partnership> selectDetail(Integer sourceParticipantId);

    @Insert("INSERT INTO Network.ParticipantPartnerships " +
            "(sourceParticipantId, targetParticipantId, lastModifiedDate, lastModifiedBy) " +
            "VALUES(#{sourceNetworkParticipantId}, #{targetNetworkParticipantId}, #{lastModifiedDateUtc}, #{lastModifiedBy})")
    void addParticipantPartnership(Partnership partnerships);

    @Select("select count(*) from Network.ParticipantPartnerships where sourceParticipantId=#{sourceNetworkParticipantId} and targetParticipantId=#{targetNetworkParticipantId}")
    Integer checkPartnershipExists(Partnership partnership);

    @Delete("DELETE from Network.ParticipantPartnerships where sourceParticipantId = #{sourceNetworkParticipantId} and targetParticipantId = #{targetNetworkParticipantId}")
    void deleteParticipantPartnership(Partnership partnership);
}
