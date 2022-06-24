package com.inttra.mercury.partnerships.persistence.mapper;

import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.mapping.StatementType;

public interface PartnershipInttraMapper {


    @Select(" CALL INTTRA.PKC_BUSINESS_PARTNER.PRC_ADD_BUSINESS_PARTNER(" +
            "#{companyId, mode=IN, jdbcType=NUMERIC}, #{partnerCompanyId, mode=IN, jdbcType=NUMERIC}," +
            " #{modifiedUserId, mode=IN, jdbcType=NUMERIC})")
    @Options(statementType = StatementType.CALLABLE)
    void addPartnership(@Param("modifiedUserId") Integer modifiedUserId,
                        @Param("companyId") Integer companyId,
                        @Param("partnerCompanyId") Integer partnerCompanyId);


    @Select(" CALL INTTRA.PKC_BUSINESS_PARTNER.PRC_DELETE_BUSINESS_PARTNER(" +
            " #{companyId, mode=IN, jdbcType=NUMERIC}, #{partnerCompanyId, mode=IN, jdbcType=NUMERIC}," +
            " #{modifiedUserId, mode=IN, jdbcType=NUMERIC})")
    @Options(statementType = StatementType.CALLABLE)
    void deletePartnership(@Param("modifiedUserId") Integer modifiedUserId,
                           @Param("companyId")Integer companyId,
                           @Param("partnerCompanyId")Integer partnerCompanyId);
}
