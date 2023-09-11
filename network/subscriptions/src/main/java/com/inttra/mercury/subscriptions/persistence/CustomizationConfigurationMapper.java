package com.inttra.mercury.subscriptions.persistence;

import com.inttra.mercury.subscriptions.model.CustomizationConfiguration;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CustomizationConfigurationMapper {

    @Select({"SELECT id, subscriptionIdentifier, module, context, displayName, name, areCarrierScacsRequired, " +
            " createdDate, createdBy, lastModifiedDate, lastModifiedBy FROM Network.Subscription_Customization_Configuration " +
            " WHERE subscriptionIdentifier = #{subscriptionIdentifier} AND module = #{module} AND context = #{context}"})
    List<CustomizationConfiguration> findCustomizations(@Param("subscriptionIdentifier") String subscriptionIdentifier, @Param("module") String module, @Param("context") String context);
}
