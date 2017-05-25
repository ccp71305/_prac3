package com.inttra.mercury.subscriptions.persistence.mapper;

import com.inttra.mercury.subscriptions.model.Action;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.model.SubscriptionQuery;
import org.apache.ibatis.annotations.Many;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;

import java.util.List;

public interface SubscriptionsMapper {
    @SelectProvider(type = SubscriptionSQLBuilder.class, method = "buildSubscriptionSearchQuery")
    @Results(id = "SubscriptionsResult", value = {
            @Result(property = "subscriptionId", column = "subscriptionId"),
            @Result(property = "participantId", column = "participantId"),
            @Result(property = "actions", column = "subscriptionId", javaType = List.class, many = @Many(select = "getActions")),
    })
    List<Subscription> querySubscriptions(SubscriptionQuery query);


    @ResultMap("SubscriptionsResult")
    @Select("SELECT subscriptionId, participantId, contextCode FROM subscriptions WHERE subscriptionId = #{subscriptionId}")
    Subscription getSubscriptionById(int subscriptionId);


    @Results(id = "ActionsResult", value = {
            @Result(property = "actionId", column = "actionId"),
            @Result(property = "subscriptionId", column = "subscriptionId"),
            @Result(property = "targetType", column = "targetType"),
            @Result(property = "targetId", column = "targetId")
    })
    @Select("SELECT actionId, subscriptionId, targetType, targetId FROM subscription_actions WHERE subscriptionId = #{subscriptionId}")
    List<Action> getActions(int subscriptionId);


    @ResultMap("ActionsResult")
    @Select("SELECT actionId, subscriptionId, targetType, targetId FROM subscription_actions WHERE actionId = #{actionId}")
    Action getActionById(int actionId);
}
