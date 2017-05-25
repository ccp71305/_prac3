package com.inttra.mercury.subscriptions.persistence.mapper;

import com.google.common.base.Joiner;
import com.google.common.base.Strings;
import com.inttra.mercury.subscriptions.model.SubscriptionQuery;
import org.apache.ibatis.jdbc.SQL;

import java.util.List;

public class SubscriptionSQLBuilder {
    public String buildSubscriptionSearchQuery(SubscriptionQuery query) {
        return new SQL() {{
            SELECT("subscriptionId, participantId, contextCode").FROM("Network.subscriptions");

            if (!Strings.isNullOrEmpty(query.getContextCode())) {
                WHERE("contextCode = #{contextCode}");
            }
            if (query.getParticipantIds() != null && !query.getParticipantIds().isEmpty()) {
                WHERE("participantId in (" + commaSeparated(query.getParticipantIds()) + ")");
            }
        }}.toString();
    }

    private static String commaSeparated(List<Integer> participantIds) {
        return Joiner.on(",").join(participantIds);
    }
}
