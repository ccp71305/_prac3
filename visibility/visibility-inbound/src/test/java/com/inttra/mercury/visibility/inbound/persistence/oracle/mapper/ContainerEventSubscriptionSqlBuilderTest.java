package com.inttra.mercury.visibility.inbound.persistence.oracle.mapper;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ContainerEventSubscriptionSqlBuilderTest {

    @Test
    void buildCoreSubscriptionQuery() {
        ContainerEventSubscriptionSqlBuilder builder = new ContainerEventSubscriptionSqlBuilder();
        String query = builder.buildCoreSubscriptionQuery(802442, 123, 1);
        assertThat(query).isNotNull().contains("subt.company_id =").contains("subt.subscription_transporter_id =").contains("subt.active = 1");

        query = builder.buildCoreSubscriptionQuery(802442, 123, 2);
        assertThat(query).isNotNull().contains("subt.company_id =").contains("subt.subscription_transporter_id =").contains("subt.active = 0");

        query = builder.buildCoreSubscriptionQuery(802442, 123, null);
        assertThat(query).isNotNull().doesNotContain("subt.active = 0");
    }
}