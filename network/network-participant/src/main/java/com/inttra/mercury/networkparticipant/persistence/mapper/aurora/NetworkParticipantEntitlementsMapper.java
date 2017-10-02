package com.inttra.mercury.networkparticipant.persistence.mapper.aurora;

import com.inttra.mercury.networkparticipant.model.Entitlement;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface NetworkParticipantEntitlementsMapper {

    @Select("select networkParticipantId, module, effectiveStartDt, effectiveEndDt from Network.Entitlement where networkParticipantId = #{id}")
    List<Entitlement> getEntitlements(int networkParticipantId);

}
