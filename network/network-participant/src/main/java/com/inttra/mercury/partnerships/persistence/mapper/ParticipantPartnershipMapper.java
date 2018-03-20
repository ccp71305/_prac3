package com.inttra.mercury.partnerships.persistence.mapper;

import com.inttra.mercury.partnerships.model.ParticipantPartnership;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface ParticipantPartnershipMapper {

    @Results(id = "ParticipantPartnershipResult", value = {
            @Result(property = "sourceNetworkParticipantId", column = "sourceParticipantId"),
            @Result(property = "targetNetworkParticipantId", column = "targetParticipantId")
    })
    @Select("select pp.sourceParticipantId, pp.targetParticipantId from Network.ParticipantPartnerships pp " +
            "WHERE sourceParticipantId = #{sourceParticipantId}")
    List<ParticipantPartnership> select(Integer sourceParticipantId);
}
