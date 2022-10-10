package com.inttra.mercury.networkparticipant.persistence.mapper.aurora;

import com.inttra.mercury.networkparticipant.model.Entitlement;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface  NetworkParticipantEntitlementsMapper {

    @Insert("INSERT INTO Entitlement " +
            "(networkParticipantId, module, effectiveStartDt, effectiveEndDt) " +
            "VALUES(#{networkParticipantId}, #{module, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, #{effectiveStartDateUtc}, #{effectiveEndDateUtc})")
    void addEntitlement(Entitlement entitlement);

    @Select("select e.networkParticipantId, e.module, e.effectiveStartDt, e.effectiveEndDt from Entitlement e " +
            "WHERE networkParticipantId = #{id}")
    @Results(id="EntitlementResult", value = {
            @Result(column = "networkParticipantId", property = "networkParticipantId"),
            @Result(column = "type", property = "type", javaType = ModuleType.class),
            @Result(column = "effectiveStartDt", property = "effectiveStartDateUtc"),
            @Result(column = "effectiveEndDt", property = "effectiveEndDateUtc"),
    })
    List<Entitlement> getEntitlements(int networkParticipantId);

    @Select("select m.code as module, m.rootPath as rootPath from Module m where m.code not in ('Shipment') order by m.code")
    @ResultMap("EntitlementResult")
    List<Entitlement> getAllEntitlements();
    @Select("select m.code as module, m.rootPath as rootPath from Module m where m.code  in ('InternalSystems') order by m.code")
    @ResultMap("EntitlementResult")
    List<Entitlement> getFtpEntitlements();
}
