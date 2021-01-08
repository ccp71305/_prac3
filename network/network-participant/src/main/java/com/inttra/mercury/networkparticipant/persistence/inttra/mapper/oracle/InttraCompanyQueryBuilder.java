package com.inttra.mercury.networkparticipant.persistence.inttra.mapper.oracle;

import org.apache.ibatis.annotations.Param;

public class InttraCompanyQueryBuilder {

    public String buildSequenceNumberQuery(@Param("sequenceName") String sequenceName) {
        return String.format("SELECT INTTRA.%s.NEXTVAL FROM DUAL", sequenceName);
    }
}
