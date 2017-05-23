package com.inttra.mercury.subscriptions.persistence.mapper;

import com.inttra.mercury.subscriptions.model.Action;
import com.inttra.mercury.subscriptions.model.SubscriptionQuery;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface SubscriptionsMapper {
    @SelectProvider(type = SubscriptionSQLBuilder.class, method = "buildSubscriptionSearchQuery")
    @Results(id="SubscriptionsResult", value = {
        @Result(property = "actionId", column = "actionId", id = true),
        @Result(property = "subscriptionId", column = "subscriptionId"),
        @Result(property = "participantId", column = "participantId"),
        @Result(property = "targetType", column = "targetType"),
        @Result(property = "targetId", column = "targetId"),
    })
    List<Action> querySubscriptions(SubscriptionQuery query);
}
