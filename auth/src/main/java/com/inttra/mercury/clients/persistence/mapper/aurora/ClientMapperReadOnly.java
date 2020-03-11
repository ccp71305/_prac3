package com.inttra.mercury.clients.persistence.mapper.aurora;

import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.clients.model.ClientRole;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 *
 */
public interface ClientMapperReadOnly {

    @Select("select c.clientId, c.clientSecret, c.clientName, c.clientType, c.emailAddress, c.tokenExpiryType, c.tokenTTL, " +
          "c.networkParticipantId, np.inttraCompanyId as companyId, c.status as status, c.domain as domain, c.callbackUrl as callbackUrl, " +
            "c.createdDate, c.createdBy, c.lastModifiedDate, c.lastModifiedBy " +
            "from Client c JOIN NetworkParticipant np on np.Id = c.networkParticipantId " +
            "where c.clientId = #{id} and c.status = #{status}")
    @Results(id="ClientResult", value = {
          @Result(column = "clientId", property = "clientId", id = true),
          @Result(column = "clientName", property = "clientName"),
          @Result(column = "clientSecret", property = "clientSecret"),
          @Result(column = "clientType", property = "clientType"),
          @Result(column = "emailAddress", property = "emailAddress"),
          @Result(column = "tokenExpiryType", property = "tokenExpiryType"),
          @Result(column = "tokenTTL", property = "tokenTtl"),
          @Result(column = "networkParticipantId", property = "networkParticipantId"),
          @Result(column = "companyId", property = "companyId"),
          @Result(column = "status", property = "status"),
          @Result(column = "domain", property = "domain"),
          @Result(column = "callbackUrl", property = "callbackUrl"),
          @Result(column = "createdDate", property = "createdDateUtc"),
          @Result(column = "createdBy", property = "createdBy"),
          @Result(column = "lastModifiedDate", property = "lastModifiedByDateUtc"),
          @Result(column = "lastModifiedBy", property = "lastModifiedBy")
    })
    Client selectById(@Param("id") String id, @Param("status") String status);

    @Select("select c.clientId, c.clientSecret, c.clientName, c.clientType, c.emailAddress, c.tokenExpiryType, c.tokenTTL, " +
            "c.networkParticipantId, c.status, c.domain, c.callbackUrl, c.createdDate, c.createdBy, c.lastModifiedDate, c.lastModifiedBy " +
            "from Client c JOIN NetworkParticipant np on np.Id = c.networkParticipantId where np.inttraCompanyId = #{companyId} " +
            "AND c.status = #{status}")
    @ResultMap("ClientResult")
    List<Client> selectByCompanyId(@Param("companyId") int companyId, @Param("status") String status);

    @Select("SELECT cr.clientId, cr.role, cr.effectiveStartDt, cr.effectiveEndDt, " +
            "cr.lastModifiedBy, cr.lastModifiedDt FROM ClientRole cr where cr.clientId = #{clientId}")
    @Results(id="ClientRoleResult", value = {
            @Result(column = "clientId", property = "clientId"),
            @Result(column = "role", property = "role"),
            @Result(column = "effectiveStartDt", property = "effectiveStartDateUtc"),
            @Result(column = "effectiveEndDt", property = "effectiveEndDateUtc"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
            @Result(column = "lastModifiedDt", property = "lastModifiedDateUtc")
    })
    List<ClientRole> getClientRoles(String clientId);

}


