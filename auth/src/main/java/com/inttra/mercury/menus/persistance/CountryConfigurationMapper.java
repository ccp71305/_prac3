package com.inttra.mercury.menus.persistance;

import com.inttra.mercury.menus.model.Country;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CountryConfigurationMapper {
    @Select("SELECT c.standardName FROM Country c INNER JOIN CountryIdentifier ci "+
            "ON c.Id  = ci.countryReferenceId AND ci.type = 'ISOAlpha2' "+
            "INNER JOIN ("+
            "SELECT pc.attributeValue FROM ProviderConfiguration pc WHERE pc.providerType = 'FreightPayment' AND pc.networkParticipantId = #{networkNPId} "+
            "AND attributeType  = 'COUNTRY') config "+
            "ON ci.value = config.attributeValue")
    @Results(id = "ProviderConfigurationResults", value = {
            @Result(property = "networkParticipantId", column = "networkParticipantId"),
            @Result(property = "standardName", column = "standardName", javaType = Country.class)})
    List<String> getProviderConfigurations(@Param("networkNPId") int networkNPId);
}
