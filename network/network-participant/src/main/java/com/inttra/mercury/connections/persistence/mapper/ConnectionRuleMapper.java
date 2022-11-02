package com.inttra.mercury.connections.persistence.mapper;

import com.inttra.mercury.connections.model.connectionrules.ConnectionRule;
import com.inttra.mercury.connections.model.connectionrules.ConnectionRuleCountry;
import com.inttra.mercury.connections.model.connectionrules.DataField;
import com.inttra.mercury.connections.model.connectionrules.DataFieldRequiredType;
import com.inttra.mercury.connections.model.connectionrules.DataFieldType;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Many;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface ConnectionRuleMapper {

    @Insert("INSERT INTO Network.ConnectionRule ( " +
            " id, networkParticipantId, ruleName, sendNotificationForNewRequests, notificationEmailAddresses, auditTrailId, active, createdDate) " +
            " VALUES (#{connRule.ruleId, jdbcType=VARCHAR}, #{connRule.networkParticipantId, jdbcType=NUMERIC}," +
            " #{connRule.ruleName, jdbcType=VARCHAR}, #{connRule.sendNotificationForNewRequests, jdbcType=BOOLEAN}, " +
            " #{connRule.notificationEmailAddressesAsString, jdbcType=VARCHAR}, #{connRule.auditTrailId, jdbcType=VARCHAR}, " +
            " #{connRule.active, jdbcType=BOOLEAN}, CURRENT_TIMESTAMP)")
    int insertConnectionRule(@Param("connRule") ConnectionRule connectionRule);

    @Insert({
            "<script>",
                "INSERT INTO Network.ConnectionRule_DataField (connectionRule_id, fieldName, customFieldId, displayName, fieldType, " +
                        "isRequired, validationRegex, errorText, `order`, createdDate) VALUES" ,
                " <foreach item='dField' collection='connRule.fields' open='' separator=',' close=''>",
                    "(",
                        "#{connRule.ruleId, jdbcType=VARCHAR}, #{dField.fieldName, jdbcType=VARCHAR}, #{dField.customFieldId, jdbcType=NUMERIC}," +
                                " #{dField.displayName, jdbcType=VARCHAR}," +
                                " #{dField.fieldType, jdbcType=VARCHAR}, #{dField.isRequired, jdbcType=VARCHAR}, " +
                                " #{dField.validationRegex, jdbcType=VARCHAR}, " +
                                " #{dField.errorText, jdbcType=VARCHAR}, #{dField.order, jdbcType=NUMERIC}, CURRENT_TIMESTAMP",
                    ")",
                "</foreach>",
            "</script>"
    })
    void insertConnectionRuleDataFields(@Param("connRule") ConnectionRule connectionRule);

    @Insert({
            "<script>",
                "INSERT INTO Network.ConnectionRule_Country (connectionRule_id, countryId, name, isoAlpha2code, createdDate) VALUES " ,
                " <foreach item='country' collection='connRule.countriesWhereRulesApplied' open='' separator=',' close=''>",
                    "(",
                        "#{connRule.ruleId, jdbcType=VARCHAR}, #{country.id, jdbcType=NUMERIC}, " +
                            "#{country.name, jdbcType=VARCHAR}, #{country.code, jdbcType=VARCHAR}, CURRENT_TIMESTAMP",
                    ")",
                "</foreach>",
            "</script>"
    })
    void insertConnectionRuleCountries(@Param("connRule") ConnectionRule connectionRule);

    @Select("SELECT id, networkParticipantId, ruleName, sendNotificationForNewRequests, notificationEmailAddresses, " +
            " auditTrailId, active FROM Network.ConnectionRule where networkParticipantId = #{networkParticipantId} order by createdDate desc")
    @Results(id = "ConnectionRuleResults", value = {
            @Result(column = "id", property = "ruleId"),
            @Result(column = "networkParticipantId", property = "networkParticipantId"),
            @Result(column = "ruleName", property = "ruleName"),
            @Result(column = "sendNotificationForNewRequests", property = "sendNotificationForNewRequests", javaType = Boolean.class),
            @Result(column = "notificationEmailAddresses", property = "notificationEmailAddressesAsString"),
            @Result(column = "auditTrailId", property = "auditTrailId"),
            @Result(column = "active", property = "active", javaType = Boolean.class),
            @Result(column = "id", property = "fields", javaType = List.class, many = @Many(select = "getConnectionDataField")),
            @Result(column = "id", property = "countriesWhereRulesApplied", javaType = List.class, many = @Many(select = "getConnectionRuleCountries"))

    })
    List<ConnectionRule> getParticipantConnectionRule(@Param("networkParticipantId") int networkParticipantId);

    @Select("SELECT id, networkParticipantId, ruleName, sendNotificationForNewRequests, notificationEmailAddresses, " +
            " auditTrailId, active FROM Network.ConnectionRule where id = #{id}")
    @ResultMap("ConnectionRuleResults")
    ConnectionRule getConnectionRuleById(@Param("id") String ruleId);


    @Select("SELECT fieldName, customFieldId," +
            " CASE fieldType " +
                " WHEN 'Custom' THEN ( " +
                        " SELECT SUBSTRING(pa.value, 5) FROM Network.ParticipantAttributes pa " +
                        " WHERE pa.name = 'CARRIER_CONNECTION_RULE_CUSTOM_FIELD' AND pa.id = crdf.customFieldId LIMIT 1) " +
                " ELSE crdf.displayName" +
                " END displayName, " +
            " fieldType, isRequired, validationRegex, errorText, `order` " +
            " FROM Network.ConnectionRule_DataField crdf where crdf.connectionRule_id = #{id}")
    @Results(id = "ConnectionRuleDataFieldResults", value = {
            @Result(column = "fieldName", property = "fieldName"),
            @Result(column = "customFieldId", property = "customFieldId"),
            @Result(column = "displayName", property = "displayName"),
            @Result(column = "fieldType", property = "fieldType", javaType = DataFieldType.class),
            @Result(column = "isRequired", property = "isRequired", javaType = DataFieldRequiredType.class),
            @Result(column = "validationRegex", property = "validationRegex"),
            @Result(column = "errorText", property = "errorText"),
            @Result(column = "order", property = "order")
    })
    List<DataField> getConnectionDataField(@Param("id") String connectionRuleId);

    @Select("SELECT countryId, name, isoAlpha2code FROM Network.ConnectionRule_Country where connectionRule_id = #{id}")
    @Results(id="ConnectionRuleCountryResult", value = {
            @Result(column = "countryId", property = "id"),
            @Result(column = "name", property = "name"),
            @Result(column = "isoAlpha2code", property = "code")
    })
    List<ConnectionRuleCountry> getConnectionRuleCountries(@Param("id") String connectionRuleId);


    @Select("SELECT DISTINCT crc.countryId, crc.name , crc.isoAlpha2code FROM ConnectionRule cr " +
            "INNER JOIN ConnectionRule_Country crc ON cr.id = crc.connectionRule_id  " +
            "WHERE cr.networkParticipantId = #{networkParticipantId} and cr.active = 1")
    @ResultMap("ConnectionRuleCountryResult")
    List<ConnectionRuleCountry> getConnectionRuleCountriesForParticipant(@Param("networkParticipantId") int networkParticipantId);


    @Delete("DELETE FROM Network.ConnectionRule_Country WHERE connectionRule_id = #{id}")
    void deleteConnectionRuleCountry(@Param("id") String connectionRuleId);

    @Delete("DELETE FROM Network.ConnectionRule_DataField WHERE connectionRule_id = #{id}")
    void deleteConnectionRuleDataField(@Param("id") String connectionRuleId);

    @Update("UPDATE Network.ConnectionRule " +
            " SET ruleName=#{connRule.ruleName, jdbcType=VARCHAR}, " +
            " sendNotificationForNewRequests=#{connRule.sendNotificationForNewRequests, jdbcType=BOOLEAN}, " +
            " notificationEmailAddresses=#{connRule.notificationEmailAddressesAsString, jdbcType=VARCHAR}, " +
            " active=#{connRule.active, jdbcType=BOOLEAN}" +
            " WHERE id=#{connRule.ruleId, jdbcType=VARCHAR}")
    int updateConnectionRule(@Param("connRule") ConnectionRule connectionRule);

    @Delete("DELETE FROM ConnectionRule_DataField WHERE connectionRule_id = #{connectionRuleId, jdbcType=VARCHAR} AND customFieldId = #{customFieldId, jdbcType=NUMERIC}")
    void deleteCustomFieldFromConnectionRule(@Param("connectionRuleId") String connectionRuleId , @Param("customFieldId") Integer customFieldId);

    @Delete("DELETE FROM Network.ConnectionRule_DataField WHERE connectionRule_id = #{connectionRuleId, jdbcType=VARCHAR}")
    void deleteDataFieldsForConnectionRule(@Param("connectionRuleId") String connectionRuleId);

    @Delete("DELETE FROM Network.ConnectionRule_Country WHERE connectionRule_id = #{connectionRuleId, jdbcType=VARCHAR}")
    void deleteRuleCountryForConnectionRule(@Param("connectionRuleId") String connectionRuleId);

    @Delete("DELETE FROM Network.ConnectionRule WHERE id = #{connectionRuleId, jdbcType=VARCHAR}")
    void deleteConnectionRule(@Param("connectionRuleId") String connectionRuleId);
}
