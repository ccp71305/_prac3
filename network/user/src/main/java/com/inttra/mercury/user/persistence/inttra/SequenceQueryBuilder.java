package com.inttra.mercury.user.persistence.inttra;

import org.apache.ibatis.annotations.Param;

public class SequenceQueryBuilder {
    public String buildSequenceNumberQuery(@Param("sequenceName") String sequenceName) {
        return String.format("SELECT INTTRA.%s.NEXTVAL FROM DUAL", sequenceName);
    }
}
