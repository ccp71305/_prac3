package com.inttra.mercury.user.persistence.mercury;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.user.persistence.mercury.model.Entitlement;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

import static com.inttra.mercury.user.persistence.mercury.UserConstant.SELECT_USER;

public interface UserReadOnlyMapper {

  @Select(
      "SELECT DISTINCT companyid from ( " +
              " Select lu.COMPANY_ID companyId from Network.LEGACY_USERS lu where " +
              " lu.USER_ACCOUNT_STATUS = 'ACT' and lu.MIGRATED = 0 AND lu.LOGIN_NAME = #{loginName} " +
              " UNION ALL " +
              " SELECT np.inttraCompanyId companyId FROM Network.`User` u  INNER JOIN Network.NetworkParticipant np " +
              " on u.networkParticipantId = np.Id where u.userStatus  = 'ACTIVE' and u.login = #{loginName} ) A limit 1")
  String getInttraCompanyIdForUserLogin(@Param("loginName") String loginName);

  @Select(SELECT_USER + "where u.login = #{loginName}")
  User getUserByLoginName(String loginName);

  @Select(SELECT_USER + "where u.login = #{loginName}")
  User validateUserLoginName(String loginName);

  @Select("select e.networkParticipantId, e.module, m.rootPath, e.effectiveStartDt, e.effectiveEndDt from Entitlement e " +
          "LEFT JOIN Module m ON m.code = e.module " +
          "WHERE networkParticipantId in (select IF(n.globalParentId IS NULL, n.Id, n.globalParentId) as id from NetworkParticipant n " +
          "where n.inttraCompanyId = #{inttraCompanyId})")
  @Results(id="EntitlementResult", value = {
          @Result(column = "networkParticipantId", property = "networkParticipantId"),
          @Result(column = "module", property = "module"),
          @Result(column = "rootPath", property = "rootPath"),
          @Result(column = "effectiveStartDt", property = "effectiveStartDateUtc"),
          @Result(column = "effectiveEndDt", property = "effectiveEndDateUtc"),
  })
  List<Entitlement> getEntitlementsForCompany(String inttraCompanyId);

}
