package com.inttra.mercury.alias.persistence;

import com.inttra.mercury.alias.model.SharedAlias;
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
            " COMPANY_ID = #{companyId, jdbcType=VARCHAR} " +
            " AND ALIAS_FOR  = #{aliasForCompanyId, jdbcType=VARCHAR} " +
            " AND ACTIVE = 1  "})
    void deActivateAllAliasForGivenPair(@Param("companyId") String companyId,
                           @Param("aliasForCompanyId") String aliasForCompanyId,
                           @Param("modifiedByUserId") BigDecimal modifiedByUserId);

    @Update({"UPDATE " + ALIAS_TABLE_NAME +
            " SET " +
            " ACTIVE = 1, " +
            " MODIFIED_DATE = SYSDATE, " +
            " MODIFIED_BY_USER_ID = #{modifiedByUserId, jdbcType=NUMERIC} " +
            " WHERE " +
            " COMPANY_ID = #{companyId, jdbcType=VARCHAR} " +
            " AND ALIAS_FOR  = #{aliasForCompanyId, jdbcType=VARCHAR} " +
            " AND ALIAS = (#{sharedAlias, jdbcType=VARCHAR}) "})
    void activateAllAliasForGivenPair(@Param("sharedAlias") String sharedAlias,
                                        @Param("companyId") String companyId,
                                        @Param("aliasForCompanyId") String aliasForCompanyId,
                                        @Param("modifiedByUserId") BigDecimal modifiedByUserId);


    @Results(id = "InttraAliasResult", value = {
            @Result(column = "id", property = "id"),
            @Result(column = "companyId", property = "companyId"),
            @Result(column = "carrierId", property = "carrierId"),
            @Result(column = "alias", property = "alias"),
            @Result(column = "defaultFlag", property = "defaultFlag"),
            @Result(column = "active", property = "active"),
    })
    @Select({"SELECT SHARED_ALIAS_ID AS id, COMPANY_ID AS companyId, ALIAS_FOR AS aliasForCompanyId, " +
            " ALIAS AS alias, DEFAULT_FLAG AS defaultFlag, ACTIVE AS active " +
            " FROM " + ALIAS_TABLE_NAME  +
            " WHERE " +
            " COMPANY_ID = #{companyId, jdbcType=VARCHAR} " +
            " AND ALIAS_FOR = #{aliasForCompanyId, jdbcType=VARCHAR} " +
            " AND UPPER (ALIAS) = #{alias, jdbcType=VARCHAR} "})
    SharedAlias getExistingAlias(@Param("alias") String sharedAlias,
                                 @Param("companyId") String companyId,
                                 @Param("aliasForCompanyId") String aliasForCompanyId);


    @Select({"SELECT INTTRA.SHARED_ALIAS_SEQ.NEXTVAL FROM DUAL"})
    Long getNextAliasSequenceNumber();


    @Insert({"INSERT INTO " + ALIAS_TABLE_NAME +
            " (SHARED_ALIAS_ID, COMPANY_ID, ALIAS_FOR, ALIAS, ALIAS_TYPE_ID, DEFAULT_FLAG, ACTIVE, " +
            " CREATED_DATE, CREATED_BY_USER_ID, MODIFIED_DATE, MODIFIED_BY_USER_ID) " +
            " VALUES " +
            " (#{aliasId, jdbcType=NUMERIC}, #{companyId, jdbcType=VARCHAR}, #{aliasForCompanyId, jdbcType=VARCHAR}," +
            " #{sharedAlias, jdbcType=VARCHAR}, 13,#{isDefault, jdbcType=NUMERIC}, 0," +
            " SYSDATE, #{userId, jdbcType=NUMERIC}, SYSDATE, #{userId, jdbcType=NUMERIC})"})
    void createSharedAlias(@Param("aliasId") BigDecimal aliasId,
                           @Param("sharedAlias") String sharedAlias,
                           @Param("isDefault") Boolean isDefault,
                           @Param("companyId") String companyId,
                           @Param("aliasForCompanyId") String aliasForCompanyId,
                           @Param("userId") BigDecimal userId);

    @Update("UPDATE INTTRA.SHARED_ALIAS " +
            " SET active = 0, modified_date = SYSDATE, modified_by_user_id =  #{userId, jdbcType=NUMERIC}" +
            " WHERE company_id = #{companyId, jdbcType=VARCHAR} AND alias_for = #{aliasForCompanyId, jdbcType=VARCHAR} " +
            " AND active = 1")
    void deactivateSharedAlias(@Param("companyId") String companyId, @Param("aliasForCompanyId") String aliasForCompanyId,  @Param("userId") BigDecimal userId);

    @Select("SELECT COUNT(shared_alias_id) ROW_COUNT FROM INTTRA.SHARED_ALIAS " +
            " WHERE company_id = #{companyId, jdbcType=VARCHAR}" +
            " AND UPPER(alias) = #{sharedAlias, jdbcType=VARCHAR}" +
            " AND active = 1")
    int getCompanySharedAliasCount(@Param("companyId") String companyId, @Param("sharedAlias") String sharedAlias);
}
