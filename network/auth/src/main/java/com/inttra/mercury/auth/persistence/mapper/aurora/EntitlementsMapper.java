package com.inttra.mercury.auth.persistence.mapper.aurora;

import com.inttra.mercury.auth.model.Entitlement;
import com.inttra.mercury.auth.model.ModuleType;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface EntitlementsMapper {

    @Select("select e.networkParticipantId, e.module, m.rootPath, e.effectiveStartDt, e.effectiveEndDt from Network.Entitlement e " +
            "LEFT JOIN Network.Module m ON m.code = e.module " +
            "WHERE networkParticipantId = #{id}")
    @Results(id="EntitlementResult", value = {
            @Result(column = "networkParticipantId", property = "networkParticipantId"),
            @Result(column = "type", property = "type", javaType = ModuleType.class),
            @Result(column = "rootPath", property = "rootPath"),
            @Result(column = "effectiveStartDt", property = "effectiveStartDateUtc"),
            @Result(column = "effectiveEndDt", property = "effectiveEndDateUtc"),
    })
    List<Entitlement> getEntitlements(int networkParticipantId);

}
