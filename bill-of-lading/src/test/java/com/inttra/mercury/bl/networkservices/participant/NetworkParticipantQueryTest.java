package com.inttra.mercury.bl.networkservices.participant;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(MockitoJUnitRunner.class)
public class NetworkParticipantQueryTest {

    @Test
    public void toMap() {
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

        assertNotNull(query.toMap());
        assertFalse(query.toMap().isEmpty());
        
        query = NetworkParticipantQuery.builder().build();
        assertNotNull(query.toMap());
        assertTrue(query.toMap().isEmpty());
    }
}