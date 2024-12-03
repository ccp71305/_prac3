package com.inttra.mercury.visibility.common.persistence.mapper;

import com.inttra.mercury.visibility.common.model.containerEvent.OutboundThreshold;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

class ContainerEventOutboundThresholdSqlBuilderTest {

    @Test
    void testBuildOutboundThresholdUpdate() {

        ContainerEventOutboundThresholdSqlBuilder builder = new ContainerEventOutboundThresholdSqlBuilder();
        OutboundThreshold outboundThreshold = OutboundThreshold.builder()
                .integrationProfileFormatId(12)
                .transactionCount(10)
                .lastExecutionDatetime(new Date().getTime())
                .lastTransactionCreationDatetime(new Date().getTime())
                .locked(1)
                .transactionsPerFile(20)
                .timeLimitInMinutes(10)
                .build();
        String query = builder.buildOutboundThresholdUpdate(outboundThreshold);
        assertThat(query).contains("integrationProfileFormatId =")
                .contains("transactionCount =")
                .contains("lastExecutionDatetime =")
                .contains("lastTransactionCreationDatetime =")
                .contains("locked =")
                .contains("transactionsPerFile =")
                .contains("timeLimitInMinutes =");
    }
}