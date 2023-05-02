package com.inttra.mercury.subscriptions.persistence;

import com.inttra.mercury.subscriptions.model.CustomizationConfiguration;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CustomizationConfigurationMapper {

    @Select({"SELECT * FROM subscription_customization_configuration WHERE subscriptionIdentifier = #{subscriptionIdentifier} AND module = #{module} AND context = #{context}"})
    List<CustomizationConfiguration> findCustomizations(@Param("subscriptionIdentifier") String subscriptionIdentifier, @Param("module") String module, @Param("context") String context);

    @Select({"SELECT name FROM subscription_customization_configuration"})
    List<String> findCustomizations();
}
