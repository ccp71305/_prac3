package com.inttra.mercury.providers.common.persistance;

import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.model.RequestType;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface ProviderInvocationMapper {

    @Insert("INSERT INTO Network.ProviderInvocation " +
            " (providerType, providerId, providerNetworkParticipantId, requestorNetworkParticipantId, requestType, " +
            " requestId, request, status, response, responseId, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy) " +
            " VALUES( " +
            " #{pi.providerType, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, " +
            " #{pi.providerId, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, " +
            " #{pi.providerNetworkParticipantId, jdbcType=INTEGER}, " +
            " #{pi.requestorNetworkParticipantId, jdbcType=INTEGER}, " +
            " #{pi.requestType, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, " +
            " #{pi.requestId}, " +
            " #{pi.request, typeHandler=com.inttra.mercury.providers.common.model.ProviderRequestTypeHandler}, " +
            " #{pi.status}, " +
            " #{pi.response, typeHandler=com.inttra.mercury.providers.common.model.ProviderResponseTypeHandler}, " +
            " #{pi.responseId}, " +
            " #{pi.active, jdbcType=BOOLEAN}, " +
            " CURRENT_TIMESTAMP, " +
            " #{pi.createdBy}, " +
            " CURRENT_TIMESTAMP, " +
            " #{pi.lastModifiedBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertProviderInvocation(@Param("pi") ProviderInvocation providerInvocation);

    @Select("SELECT Id, providerType, providerId, providerNetworkParticipantId, requestorNetworkParticipantId, requestType, requestId, " +
            " request, status, response, responseId, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
            " FROM Network.ProviderInvocation where Id = #{id}")
    @Results(id = "ProviderInvocationResult", value = {
            @Result(column = "Id", property = "id"),
            @Result(column = "providerType", property = "providerType", javaType = ProviderType.class),
            @Result(column = "providerNetworkParticipantId", property = "providerNetworkParticipantId"),
            @Result(column = "requestorNetworkParticipantId", property = "requestorNetworkParticipantId"),
            @Result(column = "requestType", property = "requestType", javaType = RequestType.class),
            @Result(column = "requestId", property = "requestId"),
            @Result(column = "request", property = "request", typeHandler = com.inttra.mercury.providers.common.model.ProviderRequestTypeHandler.class),
            @Result(column = "status", property = "status"),
            @Result(column = "response", property = "response", typeHandler = com.inttra.mercury.providers.common.model.ProviderResponseTypeHandler.class),
            @Result(column = "responseId", property = "responseId"),
            @Result(column = "active", property = "active", javaType = Boolean.class),
            @Result(column = "createdDate", property = "createdDate"),
            @Result(column = "createdBy", property = "createdBy"),
            @Result(column = "lastModifiedDate", property = "lastModifiedDate"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy")
    })
    ProviderInvocation getProviderInvocationById(@Param("id") int id);

    @Select("SELECT Id, providerType, providerId, providerNetworkParticipantId, requestorNetworkParticipantId, requestType, requestId, " +
            " request, status, response, responseId, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
            " FROM Network.ProviderInvocation where providerType = #{providerType, typeHandler=org.apache.ibatis.type.EnumTypeHandler} " +
            " and requestorNetworkParticipantId = #{requestorNetworkParticipantId}")
    @ResultMap("ProviderInvocationResult")
    List<ProviderInvocation> getProviderInvocations(@Param("providerType") ProviderType providerType,
                                                    @Param("requestorNetworkParticipantId") int requestorNetworkParticipantId);

    @Select("SELECT Id, providerType, providerId, providerNetworkParticipantId, requestorNetworkParticipantId, requestType, requestId, " +
            " request, status, response, responseId, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
            " FROM Network.ProviderInvocation where " +
            " providerType = #{providerType, typeHandler=org.apache.ibatis.type.EnumTypeHandler} " +
            " and providerNetworkParticipantId = #{providerNetworkParticipantId} " +
            " and requestorNetworkParticipantId = #{requestorNetworkParticipantId}")
    @ResultMap("ProviderInvocationResult")
    List<ProviderInvocation> getProviderInvocationByPartnership(@Param("providerType") ProviderType providerType,
                                                      @Param("providerNetworkParticipantId") int providerNetworkParticipantId,
                                                      @Param("requestorNetworkParticipantId") int requestorNetworkParticipantId);

    @Select("SELECT Id, providerType, providerId, providerNetworkParticipantId, requestorNetworkParticipantId, requestType, requestId, " +
            " request, status, response, responseId, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
            " FROM Network.ProviderInvocation where " +
            " providerType = #{providerType, typeHandler=org.apache.ibatis.type.EnumTypeHandler} " +
            " and providerNetworkParticipantId = #{providerNetworkParticipantId} " +
            " and requestorNetworkParticipantId = #{requestorNetworkParticipantId} order by lastModifiedDate desc limit 1")
    @ResultMap("ProviderInvocationResult")
    ProviderInvocation getLatestProviderInvocationByPartnership(@Param("providerType") ProviderType providerType,
                                                                @Param("providerNetworkParticipantId") int providerNetworkParticipantId,
                                                                @Param("requestorNetworkParticipantId") int requestorNetworkParticipantId);

    @Update("UPDATE Network.ProviderInvocation SET status=#{pi.status} , " +
            " response=#{pi.response, typeHandler=com.inttra.mercury.providers.common.model.ProviderResponseTypeHandler}, " +
            " responseId=#{pi.responseId}, lastModifiedDate=CURRENT_TIMESTAMP, " +
            " lastModifiedBy=#{pi.lastModifiedBy} WHERE Id= #{pi.id}")
    void updateProviderInvocationResponse(@Param("pi") ProviderInvocation providerInvocation);

    @Update("UPDATE Network.ProviderInvocation SET status=#{pi.status} , " +
            " lastModifiedDate=CURRENT_TIMESTAMP, " +
            " lastModifiedBy=#{pi.lastModifiedBy} WHERE Id= #{pi.id}")
    void updateProviderInvocationStatus(@Param("pi") ProviderInvocation providerInvocation);

    @Select("SELECT Id, providerType, providerId, providerNetworkParticipantId, requestorNetworkParticipantId, requestType, requestId, " +
            " request, status, response, responseId, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
            " FROM Network.ProviderInvocation where providerType = #{providerType, typeHandler=org.apache.ibatis.type.EnumTypeHandler} " +
            " and requestId = #{requestId} LIMIT 1")
    @ResultMap("ProviderInvocationResult")
    ProviderInvocation getProviderInvocationByRequestId(@Param("providerType") ProviderType providerType,
                                                    @Param("requestId") String requestId);

    @Select("SELECT Id, providerType, providerId, providerNetworkParticipantId, requestorNetworkParticipantId, requestType, requestId, " +
            " request, status, response, responseId, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
            " FROM Network.ProviderInvocation pi2 where pi2.providerType = #{providerType, typeHandler=org.apache.ibatis.type.EnumTypeHandler} " +
            " and pi2.providerNetworkParticipantId = #{providerNetworkParticipantId} " +
            " and pi2.requestorNetworkParticipantId in ( " +
                "SELECT DISTINCT nv1.Id as relatedNetworkParticipantId FROM ( " +
                    "SELECT COMPANY_ID, PREDECESSOR_COMPANY_ID FROM Network.COMPANY_PREDECESSOR WHERE COMPANY_ID = @pv2 " +
                    " UNION " +
                    "SELECT COMPANY_ID, PREDECESSOR_COMPANY_ID FROM " +
                        " (SELECT COMPANY_ID, PREDECESSOR_COMPANY_ID FROM Network.COMPANY_PREDECESSOR ORDER BY COMPANY_ID, PREDECESSOR_COMPANY_ID) main, " +
                        " (SELECT @pv2 := (SELECT COMPANY_ID FROM Network.COMPANY_PREDECESSOR WHERE PREDECESSOR_COMPANY_ID = #{requestorNetworkParticipantId} ORDER BY COMPANY_LEVEL DESC LIMIT 1)) mainParent " +
                        "    WHERE FIND_IN_SET(COMPANY_ID, @pv2) > 0 " +
                        "    AND @pv2 := concat(@pv2,',', PREDECESSOR_COMPANY_ID)) allrelatedCompanies " +
                        "    INNER JOIN Network.NetworkParticipant nv1 on allrelatedCompanies.PREDECESSOR_COMPANY_ID = nv1.inttraCompanyId" +
            "   ) AND pi2.status = #{status} ORDER BY pi2.createdDate ASC LIMIT 1")
    @ResultMap("ProviderInvocationResult")
    ProviderInvocation getFirstProviderInvocationForOrganization(@Param("providerType") ProviderType providerType,
                                                                 @Param("status") String status,
                                                                 @Param("providerNetworkParticipantId") int providerNetworkParticipantId,
                                                                 @Param("requestorNetworkParticipantId") int requestorNetworkParticipantId);
}
