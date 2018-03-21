package com.inttra.mercury.auth.persistence.mapper.aurora;

import org.apache.ibatis.annotations.Select;

import java.util.Set;

public interface RolesMapper {

    @Select("Select role from Network.`Role` where Module=#{module}")
    Set<String> getRolesForModule(String module);
}
