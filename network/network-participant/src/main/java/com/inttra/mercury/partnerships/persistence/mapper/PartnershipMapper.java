package com.inttra.mercury.partnerships.persistence.mapper;

import com.inttra.mercury.partnerships.model.Partnership;
import org.apache.ibatis.annotations.*;

import javax.ws.rs.DELETE;
import java.util.List;

public interface PartnershipMapper {

    @Results(id = "PartnershipResult", value = {
            @Result(property = "sourceNetworkParticipantId", column = "sourceParticipantId"),
            @Result(property = "targetNetworkParticipantId", column = "targetParticipantId")
    })
    @Select("select pp.sourceParticipantId, pp.targetParticipantId from ParticipantPartnerships pp " +
            "WHERE sourceParticipantId = #{sourceParticipantId}")
    List<Partnership> select(Integer sourceParticipantId);

    @Insert("INSERT INTO Network.ParticipantPartnerships " +
            "(sourceParticipantId, targetParticipantId, lastModifiedDate, lastModifiedBy) " +
            "VALUES(#{sourceNetworkParticipantId}, #{targetNetworkParticipantId}, #{lastModifiedDateUtc}, #{lastModifiedBy})")
    void addParticipantPartnership(Partnership partnerships);

    @Select("select count(*) from Network.ParticipantPartnerships where sourceParticipantId=#{sourceNetworkParticipantId} and targetParticipantId=#{targetNetworkParticipantId}")
    Integer checkPartnershipExists(Partnership partnership);

    @Delete("DELETE from Network.ParticipantPartnerships where sourceParticipantId = #{sourceNetworkParticipantId} and targetParticipantId = #{targetNetworkParticipantId}")
    void deleteParticipantPartnership(Partnership partnership);
}
