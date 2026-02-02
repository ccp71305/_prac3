package com.inttra.mercury.networkparticipant.persistence.mapper.aurora;

import com.inttra.mercury.networkparticipant.model.Entitlement;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.SubModule;
import com.inttra.mercury.networkparticipant.model.SubModuleEntitlement;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface NetworkParticipantEntitlementsReadOnlyMapper {

    @Select("select e.networkParticipantId, e.module, m.rootPath, e.effectiveStartDt, e.effectiveEndDt from Entitlement e " +
            "LEFT JOIN Module m ON m.code = e.module " +
            "WHERE networkParticipantId = #{id}")
    @Results(id="EntitlementResult", value = {
            @Result(column = "networkParticipantId", property = "networkParticipantId"),
            @Result(column = "module", property = "module", javaType = ModuleType.class),
            @Result(column = "effectiveStartDt", property = "effectiveStartDateUtc"),
            @Result(column = "effectiveEndDt", property = "effectiveEndDateUtc")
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
            " ON sme.submoduleId = sm.id WHERE sme.networkParticipantId =#{id} and sm.module = #{module}")
    List<SubModuleEntitlement> getSubModuleEntitlements(@Param("id") int networkParticipantId, @Param("module") String module);


    @Select("SELECT sme.id, sme.networkParticipantId, sme.submoduleId, sm.submodule, sm.lastModifiedDate, " +
            " sm.lastModifiedBy, CASE WHEN sme.networkParticipantId = (SELECT n.globalParentId FROM NetworkParticipant n WHERE n.Id = #{id} AND n.globalParentId IS NOT NULL) THEN 1 ELSE 0 END as globalParent " +
            " FROM Network.SubModuleEntitlement sme INNER JOIN Network.SubModule sm " +
            " ON sme.submoduleId = sm.id WHERE sme.networkParticipantId in (select DISTINCT id from (select n.Id as id from NetworkParticipant n where Id=#{id} " +
            " UNION select n.globalParentId as id from NetworkParticipant n where Id=#{id} and n.globalParentId IS NOT NULL) as ids) and sm.module = #{module} ORDER BY sm.submodule")
    List<SubModuleEntitlement> getSubModuleEntitlementsFromParent(@Param("id") int networkParticipantId, @Param("module") String module);

    @Select("SELECT sme.id, sme.networkParticipantId, sme.submoduleId, sm.submodule, sm.lastModifiedDate, " +
            " sm.lastModifiedBy FROM Network.SubModuleEntitlement sme INNER JOIN Network.SubModule sm " +
            " ON sme.submoduleId = sm.id WHERE sme.id = #{id}")
    SubModuleEntitlement getSubModuleEntitlementById(@Param("id") int subModuleEntitlementId);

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


    @Select("SELECT id, module, submodule, description, active, lastModifiedDate, " +
            " lastModifiedBy FROM Network.SubModule where module = #{module}")
    @ResultMap("SubmoduleResults")
    List<SubModule> getSubmodules(@Param("module") String module);
}
