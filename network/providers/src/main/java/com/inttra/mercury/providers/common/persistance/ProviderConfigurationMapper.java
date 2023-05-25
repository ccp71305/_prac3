package com.inttra.mercury.providers.common.persistance;

import com.inttra.mercury.providers.common.model.ProviderConfiguration;
import com.inttra.mercury.providers.common.model.ProviderConfigurationAttributeType;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.type.JdbcType;

import java.util.List;

public interface ProviderConfigurationMapper {

    @Select("SELECT networkParticipantId, attributeType, attributeName, attributeValue, multivalued, active " +
            " FROM Network.ProviderConfiguration cfg WHERE cfg.active = 1 and cfg.providerType = #{providerType}")
    @Results(id = "ProviderConfigurationResults", value = {
            @Result(property = "networkParticipantId", column = "networkParticipantId"),
            @Result(property = "attributeType", column = "attributeType", javaType = ProviderConfigurationAttributeType.class),
            @Result(property = "attributeName", column = "attributeName"),
            @Result(property = "attributeValue", column = "attributeValue"),
            @Result(property = "multiValued", column = "multivalued", jdbcType = JdbcType.BIT, javaType = Boolean.class),
    })
    List<ProviderConfiguration> getProviderConfigurations(@Param("providerType") String providerType);


    @Select("SELECT networkParticipantId, attributeType, attributeName, attributeValue, multivalued, active " +
            " FROM Network.ProviderConfiguration cfg WHERE cfg.active = 1 and cfg.providerType = #{providerType} " +
            " and cfg.networkParticipantId = #{providerId}")
    @ResultMap("ProviderConfigurationResults")
    List<ProviderConfiguration> getProviderConfigurationsByProviderId(@Param("providerType") String providerType, @Param("providerId") int providerId);

}
