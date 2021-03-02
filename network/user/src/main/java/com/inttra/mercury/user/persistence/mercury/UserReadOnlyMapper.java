package com.inttra.mercury.user.persistence.mercury;

import com.inttra.mercury.auth.model.User;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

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
}
