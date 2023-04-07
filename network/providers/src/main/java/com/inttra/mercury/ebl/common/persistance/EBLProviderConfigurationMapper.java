package com.inttra.mercury.ebl.common.persistance;

import com.inttra.mercury.ebl.common.model.EBLProviderConfiguration;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.type.JdbcType;

import java.util.List;

public interface EBLProviderConfigurationMapper {

    @Select("SELECT networkParticipantId, attributeName, attributeValue, multivalued, active " +
            " FROM Network.EBLProvider_Configuration ebl_cfg WHERE ebl_cfg.networkParticipantId = #{networkParticipantId} " +
            " and  ebl_cfg.active = 0")
    @Results(id = "EBLProviderConfigurationResults", value = {
            @Result(property = "networkParticipantId", column = "networkParticipantId"),
            @Result(property = "attributeName", column = "attributeName"),
            @Result(property = "attributeValue", column = "attributeValue"),
            @Result(property = "multiValued", column = "multivalued", jdbcType = JdbcType.BIT, javaType = Boolean.class),
    })
    List<EBLProviderConfiguration> getEBLProviderConfigurations(@Param("networkParticipantId") int networkParticipantId);

}
