package com.inttra.mercury.alias.persistence;

import com.inttra.mercury.alias.model.ESAlias;
import com.inttra.mercury.alias.model.InttraParticipantAlias;
import com.inttra.mercury.alias.model.InttraParticipantAliasEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.List;

public interface ParticipantAliasInttraMapper {

    String ALIAS_ENTITY_TABLE_NAME = "INTTRA.ALIAS_ENTITY";
    String ALIAS_TABLE_NAME = "INTTRA.ALIAS";

    @Insert({"INSERT INTO " + ALIAS_TABLE_NAME +
            " (ALIAS_ID, ALIAS_ENTITY_ID, ALIAS, DELETED, CREATED_DATE, MODIFIED_DATE, MODIFIED_BY_USER_ID) " +
            " VALUES (#{aliasId, jdbcType=NUMERIC}, #{aliasEntityId, jdbcType=NUMERIC}, #{alias, jdbcType=VARCHAR}, #{deleted, jdbcType=NUMERIC}, " +
            " SYSDATE, SYSDATE, #{modifiedByUserId, jdbcType=NUMERIC})"})
    void createAlias(InttraParticipantAlias alias);


    @Insert({"INSERT INTO " + ALIAS_ENTITY_TABLE_NAME +
            " (ALIAS_ENTITY_ID, ALIAS_TYPE_ID, OWNER_ENTITY_ID, OWNER_ENTITY_TYPE_ID, ENTITY_ID, PREFERRED_ALIAS_ID, " +
            " DELETED, CREATED_DATE, CREATED_BY_USER_ID, MODIFIED_DATE, MODIFIED_BY_USER_ID) " +
            " VALUES " +
            " (#{aliasEntityId, jdbcType=NUMERIC}, #{aliasTypeId, jdbcType=NUMERIC}, #{ownerEntityId, jdbcType=NUMERIC}, " +
            " #{ownerEntityTypeId, jdbcType=NUMERIC}, #{entityId, jdbcType=NUMERIC}, #{preferredAliasId, jdbcType=NUMERIC}, " +
            " #{deleted, jdbcType=NUMERIC}, SYSDATE, #{createdByUserId, jdbcType=NUMERIC}, SYSDATE, " +
            " #{modifiedByUserId, jdbcType=NUMERIC})"})
    void createAliasEntity(InttraParticipantAliasEntity aliasEntity);


    @Select({"SELECT INTTRA.ALIAS_ENTITY_SEQ.NEXTVAL FROM DUAL"})
    Long getNextAliasEntitySequenceNumber();

    @Select({"SELECT INTTRA.ALIAS_SEQ.NEXTVAL FROM DUAL"})
    Long getNextAliasSequenceNumber();

    @Select({"SELECT COUNT(1) " +
            " FROM " + ALIAS_ENTITY_TABLE_NAME + " AE, " + ALIAS_TABLE_NAME + " A " +
            " WHERE " +
            " A.ALIAS_ENTITY_ID = AE.ALIAS_ENTITY_ID AND " +
            " AE.ALIAS_TYPE_ID IN (1,3) AND " +
            " AE.OWNER_ENTITY_ID = #{ownerEntityId, jdbcType=NUMERIC} AND " +
            " AE.OWNER_ENTITY_TYPE_ID = #{ownerEntityTypeId, jdbcType=NUMERIC} AND " +
            " AE.ENTITY_ID = #{entityId, jdbcType=NUMERIC} AND " +
            " A.DELETED = 0 AND " +
            " A.ALIAS = #{alias, jdbcType=VARCHAR}"})
    int findIfAliasExists(@Param("ownerEntityId") BigDecimal ownerEntityId, @Param("ownerEntityTypeId") BigDecimal ownerEntityTypeId,
                          @Param("entityId") BigDecimal entityId, @Param("alias") String alias);

    @Results(id = "InttraAliasResult", value = {
            @Result(column = "aliasId", property = "aliasId"),
            @Result(column = "aliasEntityId", property = "aliasEntityId"),
            @Result(column = "alias", property = "alias"),
            @Result(column = "deleted", property = "deleted"),
            @Result(column = "createdDate", property = "createdDate"),
            @Result(column = "modifiedDate", property = "modifiedDate"),
            @Result(column = "modifiedByUserId", property = "modifiedByUserId"),
    })
    @Select({"SELECT A.ALIAS_ID as aliasId, A.ALIAS_ENTITY_ID as aliasEntityId, A.ALIAS as alias, A.DELETED as deleted, A.CREATED_DATE as createdDate, " +
            " A.MODIFIED_DATE as modifiedDate, A.MODIFIED_BY_USER_ID as modifiedByUserId" +
            " FROM " + ALIAS_ENTITY_TABLE_NAME + " AE, " + ALIAS_TABLE_NAME + " A " +
            " WHERE " +
            " A.ALIAS_ENTITY_ID = AE.ALIAS_ENTITY_ID AND " +
            " AE.ALIAS_TYPE_ID IN (1,3) AND " +
            " AE.OWNER_ENTITY_ID = #{ownerEntityId, jdbcType=NUMERIC} AND " +
            " AE.ENTITY_ID = #{entityId, jdbcType=NUMERIC} AND " +
            " A.ALIAS = #{alias, jdbcType=VARCHAR} AND " +
            " A.DELETED = 0 "})
    InttraParticipantAlias getAlias(@Param("alias") String alias, @Param("ownerEntityId") BigDecimal ownerEntityId, @Param("entityId") BigDecimal entityId);


    @Update({"UPDATE " + ALIAS_TABLE_NAME + " SET ALIAS = #{alias, jdbcType=VARCHAR}, ALIAS_ENTITY_ID = #{aliasEntityId, jdbcType=NUMERIC}, DELETED = #{deleted, jdbcType=NUMERIC}, " +
            " MODIFIED_DATE = SYSDATE , MODIFIED_BY_USER_ID = #{modifiedByUserId, jdbcType=NUMERIC} " +
            " WHERE ALIAS_ID = #{aliasId, jdbcType=NUMERIC}"})
    void updateAlias(InttraParticipantAlias alias);

    @Update({"UPDATE " + ALIAS_ENTITY_TABLE_NAME + " SET PREFERRED_ALIAS_ID = #{preferredAliasId, jdbcType=NUMERIC}," +
            " ALIAS_TYPE_ID = #{aliasTypeId, jdbcType=NUMERIC}, " +
            " MODIFIED_DATE = SYSDATE, MODIFIED_BY_USER_ID = #{modifiedByUserId, jdbcType=NUMERIC} " +
            " WHERE ALIAS_ENTITY_ID = #{aliasEntityId, jdbcType=NUMERIC}"})
    void updateAliasEntity(InttraParticipantAliasEntity aliasEntity);


    @Select({"SELECT ALIAS_ID as aliasId, ALIAS_ENTITY_ID as aliasEntityId, ALIAS as alias, DELETED as deleted, CREATED_DATE as createdDate, " +
            " MODIFIED_DATE as modifiedDate, MODIFIED_BY_USER_ID as modifiedByUserId" +
            " FROM " + ALIAS_TABLE_NAME +
            " WHERE ALIAS_ID = #{id, jdbcType=NUMERIC}"})
    InttraParticipantAlias getAliasById(@Param("id") BigDecimal id);


    @Select({"SELECT ALIAS_ENTITY_ID as aliasEntityId, ALIAS_TYPE_ID as aliasTypeId, OWNER_ENTITY_ID as ownerEntityId, " +
            " OWNER_ENTITY_TYPE_ID as ownerEntityTypeId, ENTITY_ID as entityId, PREFERRED_ALIAS_ID as preferredAliasId, DELETED as deleted, " +
            " CREATED_DATE as createdDate, CREATED_BY_USER_ID as createdByUserId, MODIFIED_DATE as modifiedDate, MODIFIED_BY_USER_ID as modifiedByUserId " +
            " FROM " + ALIAS_ENTITY_TABLE_NAME +
            " WHERE ALIAS_ENTITY_ID = #{id, jdbcType=NUMERIC}"})
    InttraParticipantAliasEntity getAliasEntityById(@Param("id") BigDecimal id);


    @Select({"SELECT ALIAS_ENTITY_ID as aliasEntityId, ALIAS_TYPE_ID as aliasTypeId, OWNER_ENTITY_ID as ownerEntityId, " +
            " OWNER_ENTITY_TYPE_ID as ownerEntityTypeId, ENTITY_ID as entityId, PREFERRED_ALIAS_ID as preferredAliasId, DELETED as deleted, " +
            " CREATED_DATE as createdDate, CREATED_BY_USER_ID as createdByUserId, MODIFIED_DATE as modifiedDate, MODIFIED_BY_USER_ID as modifiedByUserId " +
            " FROM " + ALIAS_ENTITY_TABLE_NAME + " WHERE ALIAS_TYPE_ID = #{aliasTypeId, jdbcType=NUMERIC} AND " +
            " OWNER_ENTITY_ID = #{ownerEntityId, jdbcType=NUMERIC}  AND OWNER_ENTITY_TYPE_ID = #{ownerEntityTypeId, jdbcType=NUMERIC} AND " +
            " ENTITY_ID = #{entityId, jdbcType=NUMERIC}"})
    InttraParticipantAliasEntity getAliasEntityByEntityInfo(@Param("aliasTypeId") int aliasTypeId, @Param("ownerEntityId") BigDecimal ownerEntityId,
                                                            @Param("ownerEntityTypeId") BigDecimal ownerEntityTypeId, @Param("entityId") BigDecimal entityId);

    @Select({" SELECT COMPANY_ID, ALIAS_TYPE, ALIAS_FOR, ALIAS, NAME_FLAG, DESCRIPTION, PREFERRED_FLAG FROM INTTRA.ES_ALIAS" +
            " WHERE COMPANY_ID =  #{companyId, jdbcType=VARCHAR} " +
            " AND ALIAS_TYPE = 'COMPANY' " +
            " AND ALIAS_FOR = #{aliasFor, jdbcType=VARCHAR} " +
            " AND PREFERRED_FLAG = 'Y' " +
            "AND NAME_FLAG = 'N'"})
    @Results(id = "ESAliasResults", value = {
            @Result(property = "companyId", column = "COMPANY_ID"),
            @Result(property = "aliasType", column = "ALIAS_TYPE"),
            @Result(property = "aliasFor", column = "ALIAS_FOR"),
            @Result(property = "alias", column = "ALIAS"),
            @Result(property = "nameFlag", column = "NAME_FLAG"),
            @Result(property = "description", column = "DESCRIPTION"),
            @Result(property = "preferredFlag", column = "PREFERRED_FLAG")
    })
    List<ESAlias> getESAliases(@Param("companyId") String companyId, @Param("aliasFor") String aliasFor);

    @Update(" UPDATE INTTRA.ES_ALIAS " +
            " SET NAME_FLAG =  #{esAlias.nameFlag, jdbcType=VARCHAR}, PREFERRED_FLAG =  #{esAlias.preferredFlag, jdbcType=VARCHAR} " +
            " WHERE COMPANY_ID = #{esAlias.companyId, jdbcType=VARCHAR} " +
            " AND ALIAS_FOR =  #{esAlias.aliasFor, jdbcType=VARCHAR} " +
            " AND ALIAS_TYPE = 'COMPANY' ")
    void updateEDIFlagsForAllESAlias(@Param("esAlias") ESAlias esAlias);

    @Update(" UPDATE INTTRA.ES_ALIAS " +
            " SET NAME_FLAG =  'Y', PREFERRED_FLAG =  'N' " +
            " WHERE COMPANY_ID = #{esAlias.companyId, jdbcType=VARCHAR} " +
            " AND ALIAS_FOR =  #{esAlias.aliasFor, jdbcType=VARCHAR} " +
            " AND ALIAS_TYPE = 'COMPANY' AND ALIAS =  #{esAlias.alias, jdbcType=VARCHAR} ")
    void deactivateESAlias(@Param("esAlias") ESAlias esAlias);

    @Insert("INSERT INTO INTTRA.ES_ALIAS (company_id, alias_type, alias_for, alias, name_flag, description, preferred_flag)  " +
            " VALUES (#{esAlias.companyId, jdbcType=VARCHAR}, 'COMPANY',  #{esAlias.aliasFor, jdbcType=VARCHAR}, " +
            " #{esAlias.alias, jdbcType=VARCHAR}, #{esAlias.nameFlag, jdbcType=VARCHAR}, #{esAlias.description, jdbcType=VARCHAR}, " +
            " #{esAlias.preferredFlag, jdbcType=VARCHAR})")
    void insertESAlias(@Param("esAlias") ESAlias esAlias);

    @Select({"SELECT count(1) " +
            " FROM INTTRA.ES_ALIAS A " +
            " WHERE A.ALIAS_TYPE = 'COMPANY'" +
            " AND A.COMPANY_ID = #{esAlias.companyId, jdbcType=VARCHAR} " +
            " AND UPPER((A.ALIAS) = #{esAlias.alias, jdbcType=VARCHAR} " +
            " AND A.ALIAS_FOR = #{esAlias.aliasFor, jdbcType=VARCHAR} "})
    int getESAliasCountInDB(@Param("esAlias") ESAlias esAlias);
}
