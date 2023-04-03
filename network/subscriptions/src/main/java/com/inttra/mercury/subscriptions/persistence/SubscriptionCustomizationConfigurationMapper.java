package com.inttra.mercury.subscriptions.persistence;

import com.inttra.mercury.subscriptions.model.SubscriptionCustomizationConfiguration;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface SubscriptionCustomizationConfigurationMapper {

    @Select({"SELECT * FROM subscription_customization_configuration WHERE subscription_type = #{subscription_type} AND module = #{module} AND context = #{context}"})
    List<SubscriptionCustomizationConfiguration> findCustomizationsByTypeModuleContext(@Param("subscription_type") String subscriptionType, @Param("module") String module, @Param("context") String context);

}
