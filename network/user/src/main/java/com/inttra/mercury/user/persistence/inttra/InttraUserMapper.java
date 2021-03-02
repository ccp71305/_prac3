package com.inttra.mercury.user.persistence.inttra;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface InttraUserMapper {

    @Select("select user_group_id from inttra.es_user_group where delete_date is null and company_id=${companyId} and name='DEFAULT'")
    Long getUserGroupIdForCompany(@Param("companyId") String companyId);

}
