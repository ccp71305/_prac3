package com.inttra.mercury.networkparticipant.persistence.inttra.mapper.oracle;

import org.apache.ibatis.annotations.Select;

public interface InttraUserMapper {

    @Select("SELECT  COUNT(1) FROM INTTRA.ES_USER WHERE password = #{password}")
    int checkIfUserPasswordExists(String password);

  @Select( "SELECT EU.USER_ID FROM INTTRA.ES_USER EU, INTTRA.ES_USER_GROUP EUG, INTTRA.ES_USER_GROUP_USERS EUGU" +
          " WHERE EU.LOGIN_NAME = #{loginName, jdbcType=VARCHAR} AND EU.USER_ID = EUGU.USER_ID AND " +
          " EUGU.USER_GROUP_ID = EUG.USER_GROUP_ID AND EU.DELETED_DATE IS NULL")
  Long getUserIdByLoginName(String loginName);
}
