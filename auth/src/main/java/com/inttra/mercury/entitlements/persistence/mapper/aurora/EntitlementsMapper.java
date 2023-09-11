package com.inttra.mercury.entitlements.persistence.mapper.aurora;

import com.inttra.mercury.entitlements.model.Entitlement;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface EntitlementsMapper {

    @Select("select e.networkParticipantId, e.module, m.rootPath, e.effectiveStartDt, e.effectiveEndDt from Entitlement e " +
            "LEFT JOIN Module m ON m.code = e.module " +
            "WHERE networkParticipantId in (select IF(n.globalParentId IS NULL, n.Id, n.globalParentId) as id from NetworkParticipant n where Id=#{id})")
    @Results(id="EntitlementResult", value = {
            @Result(column = "networkParticipantId", property = "networkParticipantId"),
            @Result(column = "module", property = "module"),
            @Result(column = "rootPath", property = "rootPath"),
            @Result(column = "effectiveStartDt", property = "effectiveStartDateUtc"),
            @Result(column = "effectiveEndDt", property = "effectiveEndDateUtc"),
    })
    List<Entitlement> getEntitlements(int networkParticipantId);

    @Select("select e.networkParticipantId, e.module, m.rootPath, e.effectiveStartDt, e.effectiveEndDt from Entitlement e " +
            "LEFT JOIN Module m ON m.code = e.module " +
            "WHERE networkParticipantId in (select IF(n.globalParentId IS NULL, n.Id, n.globalParentId) as id from NetworkParticipant n " +
            "where n.inttraCompanyId = #{inttraCompanyId})")
    @ResultMap("EntitlementResult")
    List<Entitlement> getEntitlementsForCompany(String inttraCompanyId);

    @Select("select m.code as module, m.rootPath as rootPath from Module m ")
    @ResultMap("EntitlementResult")
    List<Entitlement> getAllEntitlements();

    @Select("SELECT (np.inttraCompanyId = #{inttraCompanyId})   FROM Network.ProviderConfiguration pc " +
            " INNER JOIN Network.NetworkParticipant np ON pc.networkParticipantId  = np.Id " +
            " WHERE pc.providerType = 'EBillOfLadingProvider'  " +
            " AND pc.attributeName  = 'providerNetworkParticipant' AND pc.attributeType  = 'NETWORK_PARTICIPANT'")
    int isCompanyEBillOfLadingProvider(@Param("inttraCompanyId") Integer inttraCompanyId);

}
