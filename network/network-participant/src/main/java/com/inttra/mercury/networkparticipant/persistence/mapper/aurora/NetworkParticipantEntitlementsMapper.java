package com.inttra.mercury.networkparticipant.persistence.mapper.aurora;

import com.inttra.mercury.networkparticipant.model.Entitlement;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.SubModule;
import com.inttra.mercury.networkparticipant.model.SubModuleEntitlement;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Many;
import org.apache.ibatis.annotations.Param;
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

    @Select("select e.networkParticipantId, e.module, m.rootPath, e.effectiveStartDt, e.effectiveEndDt from Entitlement e " +
            "LEFT JOIN Module m ON m.code = e.module " +
            "WHERE networkParticipantId in (select IF(n.globalParentId IS NULL, n.Id, n.globalParentId) as id from NetworkParticipant n where Id=#{id})")
    @Results(id="EntitlementResult", value = {
            @Result(column = "networkParticipantId", property = "networkParticipantId"),
            @Result(column = "module", property = "module", javaType = ModuleType.class),
            @Result(column = "effectiveStartDt", property = "effectiveStartDateUtc"),
            @Result(column = "effectiveEndDt", property = "effectiveEndDateUtc"),
            @Result(property = "subModules", column = "networkParticipantId", javaType = List.class,
                    many = @Many(select = "getSubEntitlements")),
    })
    List<Entitlement> getEntitlements(@Param("id") int networkParticipantId);

    @Select("select m.code as module, m.rootPath as rootPath from Module m where m.code not in ('Shipment') order by m.code")
    @ResultMap("EntitlementResult")
    List<Entitlement> getAllEntitlements();
    @Select("select m.code as module, m.rootPath as rootPath from Module m where m.code  in ('InternalSystems') order by m.code")
    @ResultMap("EntitlementResult")
    List<Entitlement> getFtpEntitlements();


    @Select("SELECT sme.id, sme.networkParticipantId, sme.submoduleId, sm.submodule, sm.lastModifiedDate, " +
            " sm.lastModifiedBy FROM Network.SubModuleEntitlement sme INNER JOIN Network.SubModule sm " +
            " ON sme.submoduleId = sm.id WHERE sme.networkParticipantId = #{id}")
    List<SubModuleEntitlement> getSubEntitlements(@Param("id") int networkParticipantId);


    @Insert("INSERT INTO Network.SubModuleEntitlement " +
            " (networkParticipantId, submoduleId, lastModifiedDate, lastModifiedBy) " +
            " VALUES (#{sme.networkParticipantId ,jdbcType=NUMERIC}, #{sme.submoduleId ,jdbcType=NUMERIC}, " +
            " CURRENT_TIMESTAMP, #{sme.lastModifiedBy, jdbcType=VARCHAR})")
    void insertSubModuleEntitlement(@Param("sme") SubModuleEntitlement subModuleEntitlement);


    @Select("SELECT id, module, submodule, description, active, lastModifiedDate, " +
            " lastModifiedBy FROM Network.SubModule")
    @Results(id="SubmoduleResults", value = {
            @Result(column = "id", property = "id"),
            @Result(column = "module", property = "module", javaType = ModuleType.class),
            @Result(column = "submodule", property = "subModule"),
            @Result(column = "description", property = "description"),
            @Result(column = "active", property = "active", javaType = Boolean.class),
            @Result(column = "lastModifiedDate", property = "lastModifiedDate"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy")
    })
    List<SubModule> getAllSubmodules();
}
