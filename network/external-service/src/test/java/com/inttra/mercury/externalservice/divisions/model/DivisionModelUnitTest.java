package com.inttra.mercury.externalservice.divisions.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class DivisionModelUnitTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void builder_setsAllFields() {
        Division division = Division.builder()
                .inttraCompanyId(1234)
                .name("Acme Division")
                .build();

        assertNotNull(division);
        assertEquals(1234, division.getInttraCompanyId());
        assertEquals("Acme Division", division.getName());
    }

    @Test
    void noArgsConstructor_andSetters() {
        Division division = new Division();
        division.setInttraCompanyId(2000);
        division.setName("Primary Company");

        assertEquals(2000, division.getInttraCompanyId());
        assertEquals("Primary Company", division.getName());
    }

    @Test
    void jsonSerialization_containsExpectedFields() throws Exception {
        Division division = Division.builder()
                .inttraCompanyId(5678)
                .name("Child Company")
                .build();

        String json = objectMapper.writeValueAsString(division);

        assertNotNull(json);
        assertEquals(true, json.contains("\"inttraCompanyId\":5678"));
        assertEquals(true, json.contains("\"name\":\"Child Company\""));
    }
}
