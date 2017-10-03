package com.inttra.mercury.networkparticipant.persistence.mapper.aurora;

import com.inttra.mercury.networkparticipant.model.Entitlement;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface NetworkParticipantEntitlementsMapper {

    @Insert("INSERT INTO Network.Entitlement " +
            "(networkParticipantId, module, effectiveStartDt, effectiveEndDt) " +
            "VALUES(#{networkParticipantId}, #{module, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, #{effectiveStartDateUtc}, #{effectiveEndDateUtc})")
    void addEntitlement(Entitlement entitlement);

    @Select("select networkParticipantId, module, effectiveStartDt, effectiveEndDt from Network.Entitlement where networkParticipantId = #{id}")
    @Results(id="EntitlementResult", value = {
            @Result(column = "networkParticipantId", property = "networkParticipantId"),
            @Result(column = "type", property = "type", javaType = ModuleType.class),
            @Result(column = "effectiveStartDt", property = "effectiveStartDateUtc"),
            @Result(column = "effectiveEndDt", property = "effectiveEndDateUtc"),
    })
    List<Entitlement> getEntitlements(int networkParticipantId);

}
