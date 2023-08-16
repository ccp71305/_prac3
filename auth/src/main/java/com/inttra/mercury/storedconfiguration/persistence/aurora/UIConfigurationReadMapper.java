package com.inttra.mercury.storedconfiguration.persistence.aurora;

import com.inttra.mercury.storedconfiguration.model.UIConfigurationEntry;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface UIConfigurationReadMapper {

    @Select("SELECT `name`, `value` FROM `Network`.`UIConfiguration` where name = #{name} ORDER BY lastModifiedTimestamp DESC LIMIT 1")
    UIConfigurationEntry selectSingleConfigurationNamedEntry(@Param("name") String name);

    @Select("SELECT `name`, `value` FROM `Network`.`UIConfiguration`")
    List<UIConfigurationEntry> selectAll();

    @Select("SELECT 'premiumVisibilityEnabled' AS name, " +
            " CASE " +
            "   WHEN sme.networkParticipantId IS NULL THEN 'false' " +
            "   ELSE 'true'" +
            " END AS value" +
            " FROM Network.SubModule sm " +
            " LEFT OUTER JOIN Network.SubModuleEntitlement sme ON sme.submoduleId = sm.id" +
            " AND sme.networkParticipantId in (select IF(n.globalParentId IS NULL, n.Id, n.globalParentId) " +
            " as id from NetworkParticipant n where Id = #{networkParticipantId}) " +
            " WHERE sm.module = 'ContainerEvent' AND sm.submodule = 'PremiumVisibility' ")
    UIConfigurationEntry getPremiumVisibilityFlag(@Param("networkParticipantId") int networkParticipantId);
}
