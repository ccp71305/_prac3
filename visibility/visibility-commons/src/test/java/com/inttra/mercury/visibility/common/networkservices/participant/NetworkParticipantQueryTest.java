package com.inttra.mercury.visibility.common.networkservices.participant;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class NetworkParticipantQueryTest {

    @Test
    void toMap() {

        NetworkParticipantQuery query = NetworkParticipantQuery.builder()
                .type("type")
                .carrierId("802435")
                .globalId("12345")
                .globalParentId("1234567")
                .inttraCompanyId("802435")
                .name("CA200")
                .name1("CA20001")
                .name2("CA20002")
                .networkFunctionCode("Carrier")
                .scacCode("CA20")
                .status("Active")
                .build();

        assertThat(query.toMap()).isNotNull().isNotEmpty();
        query = NetworkParticipantQuery.builder().build();
        assertThat(query.toMap()).isNotNull().isEmpty();
    }
}