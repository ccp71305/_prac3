package com.inttra.mercury.subscriptions.persistence.mapper;

import com.google.common.base.Joiner;
import com.google.common.base.Strings;
import com.inttra.mercury.subscriptions.model.SubscriptionQuery;
import org.apache.ibatis.jdbc.SQL;

import java.util.List;

public class SubscriptionSQLBuilder {
    public String buildSubscriptionSearchQuery(SubscriptionQuery query) {
        return new SQL() {{
            SELECT("s.subscriptionId, s.participantId, a.actionId, a.targetType, a.targetId").FROM("Network.subscriptions s");
            JOIN("Network.subscription_actions a ON s.subscriptionId = a.subscriptionId");

            if (!Strings.isNullOrEmpty(query.getContextEventType())) {
                WHERE("s.contextCode = #{contextEventType}");
            }
            if (query.getParticipantIds() != null && !query.getParticipantIds().isEmpty()) {
                WHERE("s.subscriptionId in (" + commaSeparated(query.getParticipantIds()) + ")");
            }
        }}.toString();
    }

    private static String commaSeparated(List<Integer> participantIds) {
        return Joiner.on(",").join(participantIds);
    }
}
