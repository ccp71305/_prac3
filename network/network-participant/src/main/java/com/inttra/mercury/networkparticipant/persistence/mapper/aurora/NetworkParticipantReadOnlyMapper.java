package com.inttra.mercury.networkparticipant.persistence.mapper.aurora;

import com.inttra.mercury.networkparticipant.model.NetworkParticipantAttribute;
import org.apache.ibatis.annotations.Param;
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
}
