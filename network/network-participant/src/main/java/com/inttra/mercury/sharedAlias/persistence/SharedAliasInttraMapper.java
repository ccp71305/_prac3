package com.inttra.mercury.sharedAlias.persistence;

import com.inttra.mercury.sharedAlias.model.SharedAlias;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;

public interface SharedAliasInttraMapper {

    String ALIAS_TABLE_NAME = "INTTRA.SHARED_ALIAS";


    @Update({"UPDATE " + ALIAS_TABLE_NAME +
            " SET " +
            " ACTIVE = 0, " +
            " MODIFIED_DATE = SYSDATE, " +
            " MODIFIED_BY_USER_ID = #{modifiedByUserId, jdbcType=NUMERIC} " +
            " WHERE " +
            " COMPANY_ID = #{carrierId, jdbcType=NUMERIC} " +
            " AND ALIAS_FOR  = #{customerId, jdbcType=NUMERIC} " +
            " AND ACTIVE = 1  "})
    void deActivateAllAliasForGivenPair(@Param("carrierId") String carrierId,
                           @Param("customerId") String customerId,
                           @Param("modifiedByUserId") BigDecimal modifiedByUserId);

    @Update({"UPDATE " + ALIAS_TABLE_NAME +
            " SET " +
            " ACTIVE = 1, " +
            " MODIFIED_DATE = SYSDATE, " +
            " MODIFIED_BY_USER_ID = #{modifiedByUserId, jdbcType=NUMERIC} " +
            " WHERE " +
            " COMPANY_ID = #{carrierId, jdbcType=NUMERIC} " +
            " AND ALIAS_FOR  = #{customerId, jdbcType=NUMERIC} " +
            " AND ALIAS = (#{sharedAlias, jdbcType=VARCHAR}) "})
    void activateAllAliasForGivenPair(@Param("sharedAlias") String sharedAlias,
                                        @Param("carrierId") String carrierId,
                                        @Param("customerId") String customerId,
                                        @Param("modifiedByUserId") BigDecimal modifiedByUserId);


    @Results(id = "InttraAliasResult", value = {
            @Result(column = "id", property = "id"),
            @Result(column = "companyId", property = "companyId"),
            @Result(column = "carrierId", property = "carrierId"),
            @Result(column = "alias", property = "alias"),
            @Result(column = "defaultFlag", property = "defaultFlag"),
            @Result(column = "active", property = "active"),
    })
    @Select({"SELECT SHARED_ALIAS_ID AS id, COMPANY_ID AS companyId, ALIAS_FOR AS carrierId, " +
            " ALIAS AS alias, DEFAULT_FLAG AS defaultFlag, ACTIVE AS active " +
            " FROM " + ALIAS_TABLE_NAME  +
            " WHERE " +
            " COMPANY_ID = #{customerId, jdbcType=NUMERIC} " +
            " AND ALIAS_FOR = #{carrierId, jdbcType=NUMERIC} " +
            " AND UPPER (ALIAS) = #{alias, jdbcType=VARCHAR} "})
    SharedAlias getExistingAlias(@Param("alias") String sharedAlias,
                                 @Param("carrierId") String carrierId,
                                 @Param("customerId") String customerId);


    @Select({"SELECT INTTRA.SHARED_ALIAS_SEQ.NEXTVAL FROM DUAL"})
    Long getNextAliasSequenceNumber();


    @Insert({"INSERT INTO " + ALIAS_TABLE_NAME +
            " (SHARED_ALIAS_ID, COMPANY_ID, ALIAS_FOR, ALIAS, ALIAS_TYPE_ID, DEFAULT_FLAG, ACTIVE, " +
            " CREATED_DATE, CREATED_BY_USER_ID, MODIFIED_DATE, MODIFIED_BY_USER_ID) " +
            " VALUES " +
            " (#{aliasId, jdbcType=NUMERIC}, #{customerId, jdbcType=NUMERIC}, #{carrierId, jdbcType=NUMERIC}," +
            " #{sharedAlias, jdbcType=VARCHAR}, 13,#{isDefault, jdbcType=NUMERIC}, 0," +
            " SYSDATE, #{userId, jdbcType=NUMERIC}, SYSDATE, #{userId, jdbcType=NUMERIC})"})
    void createSharedAlias(@Param("aliasId") BigDecimal aliasId,
                           @Param("sharedAlias") String sharedAlias,
                           @Param("isDefault") Boolean isDefault,
                           @Param("carrierId") String carrierId,
                           @Param("customerId") String customerId,
                           @Param("userId") BigDecimal userId);
}
