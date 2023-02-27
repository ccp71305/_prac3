package com.inttra.mercury.connections.persistence.mapper;

import com.inttra.mercury.connections.model.connectionrules.ConnectionRule;
import com.inttra.mercury.connections.model.connectionrules.ConnectionRuleCountry;
import com.inttra.mercury.connections.persistence.model.inttra.InttraData;
import org.apache.ibatis.annotations.Many;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface ConnectionRuleInttraMapper {

    @Select("SELECT prra.PARTNER_REQ_RULE_ATTR_VALUE FROM INTTRA.PARTNER_REQ_RULE prr " +
            "INNER JOIN INTTRA.PARTNER_REQ_RULE_ATTR prra ON prr.PARTNER_REQ_RULE_ID = prra.PARTNER_REQ_RULE_ID " +
            "WHERE prr.PARTNER_REQ_RULE_TYPE_ID = 1 AND prr.CARRIER_ID = #{carrierINTTRACompanyId, jdbcType=NUMERIC} AND prr.DELETED = 0 AND ROWNUM = 1")
    String getConnectionRuleStatusValue(@Param("carrierINTTRACompanyId") Integer carrierInttraCompanyId);

    @Select("SELECT ega.COUNTRY_UN_CODE FROM  INTTRA.PARTNER_REQ_RULE prr " +
            "INNER JOIN INTTRA.PARTNER_REQ_RULE_ATTR prra ON prr.PARTNER_REQ_RULE_ID = prra.PARTNER_REQ_RULE_ID " +
            "INNER JOIN INTTRA.PARTNER_REQ_RULE_ATTR_TYPE prrat ON prra.PARTNER_REQ_RULE_ATTR_TYPE_ID = prrat.PARTNER_REQ_RULE_ATTR_TYPE_ID " +
            "INNER JOIN INTTRA.PARTNER_REQ_RULE_ATTR_DETAIL prrad ON prra.PARTNER_REQ_RULE_ATTR_ID = prrad.PARTNER_REQ_RULE_ATTR_ID " +
            "INNER JOIN INTTRA.ES_GEOGRAPHY_AREA ega ON prrad.PARTNER_REQ_RULE_COUNTRY = ega.GEOGRAPHY_AREA_ID " +
            "WHERE prr.PARTNER_REQ_RULE_TYPE_ID = 2 AND prr.DELETED = 0 AND prr.CARRIER_ID = #{carrierINTTRACompanyId, jdbcType=NUMERIC}")
    List<String> getConnectionRulesExcludedCountryCodes(@Param("carrierINTTRACompanyId") Integer carrierInttraCompanyId);



    @Select("SELECT prr.PARTNER_REQ_RULE_ID, prr.PARTNER_REQ_RULE_NAME " +
            "FROM INTTRA.PARTNER_REQ_RULE prr WHERE prr.PARTNER_REQ_RULE_TYPE_ID = 3 " +
            " and prr.CARRIER_ID = #{carrierINTTRACompanyId, jdbcType=NUMERIC} AND prr.DELETED = 0")
    @Results( id = "ConnectionRuleResults" , value = {
            @Result(column = "PARTNER_REQ_RULE_NAME", property = "ruleName"),
            @Result(column = "PARTNER_REQ_RULE_ID", property = "ruleId"),
            @Result(column = "active", property = "active", javaType = Boolean.class),
            @Result(column = "PARTNER_REQ_RULE_ID", property = "notificationEmailAddresses", javaType = List.class, many = @Many(select = "getInttraListOfNotificationEmailAddresses", columnPrefix = "prr")),
            @Result(column = "PARTNER_REQ_RULE_ID", property = "countriesWhereRulesApplied", javaType = List.class, many = @Many(select = "getInttraListOfCountries", columnPrefix = "prr"))

    })
    List<ConnectionRule> getConnectionRules(@Param("carrierINTTRACompanyId") Integer carrierInttraCompanyId);


    @Select("SELECT prra.PARTNER_REQ_RULE_ATTR_TYPE_ID , prra.PARTNER_REQ_RULE_ATTR_VALUE FROM INTTRA.PARTNER_REQ_RULE_ATTR prra " +
            " WHERE prra.PARTNER_REQ_RULE_ID = #{inttraRuleId, jdbcType=NUMERIC} and prra.PARTNER_REQ_RULE_ATTR_TYPE_ID in (3, 4, 5, 6,7, 9, 11) " +
            " and prra.DELETED = 0")
    @Results(id = "StaticDataListResults", value = {
            @Result(column = "PARTNER_REQ_RULE_ATTR_TYPE_ID", property = "id"),
            @Result(column = "PARTNER_REQ_RULE_ATTR_VALUE", property = "value")
    })
    List<InttraData> getInttraStaticDataList(@Param("inttraRuleId") int inttraRuleId);

    @Select("SELECT ega.COUNTRY_UN_CODE " +
            "FROM INTTRA.PARTNER_REQ_RULE_ATTR prra " +
            "INNER JOIN INTTRA.PARTNER_REQ_RULE_ATTR_DETAIL prrad on prra.PARTNER_REQ_RULE_ATTR_ID = prrad.PARTNER_REQ_RULE_ATTR_ID " +
            "INNER JOIN INTTRA.ES_GEOGRAPHY_AREA ega ON prrad.PARTNER_REQ_RULE_COUNTRY = ega.GEOGRAPHY_AREA_ID " +
            "WHERE prra.PARTNER_REQ_RULE_ID = #{inttraRuleId, jdbcType=NUMERIC} and prra.PARTNER_REQ_RULE_ATTR_TYPE_ID = 8 " +
            "and prra.DELETED = 0")
    @Results(id = "CountryListResults", value = {
            @Result(column = "COUNTRY_UN_CODE", property = "code")
    })
    List<ConnectionRuleCountry> getInttraListOfCountries(@Param("inttraRuleId") int inttraRuleId);


    @Select("SELECT prrad.PARTNER_REQ_RULE_EMAIL" +
            " FROM INTTRA.PARTNER_REQ_RULE_ATTR prra " +
            " INNER JOIN INTTRA.PARTNER_REQ_RULE_ATTR_DETAIL prrad on prra.PARTNER_REQ_RULE_ATTR_ID = prrad.PARTNER_REQ_RULE_ATTR_ID " +
            " WHERE prra.PARTNER_REQ_RULE_ID = #{inttraRuleId, jdbcType=NUMERIC} and prra.PARTNER_REQ_RULE_ATTR_TYPE_ID = 10 " +
            " and prra.DELETED = 0 AND prrad.DELETED = 0")
    List<String> getInttraListOfNotificationEmailAddresses(@Param("inttraRuleId") int inttraRuleId);
}
