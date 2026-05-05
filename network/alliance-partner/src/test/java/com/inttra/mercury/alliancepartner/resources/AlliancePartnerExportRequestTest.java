package com.inttra.mercury.alliancepartner.resources;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.inttra.mercury.alliancepartner.model.AlliancePartnerExportRequest;

class AlliancePartnerExportRequestTest {

    @Test
    void testConstructorWithNull() {
        AlliancePartnerExportRequest request = new AlliancePartnerExportRequest(null);
        assertNotNull(request);
    }

    @Test
    void testConstructorWithEmptyList() {
        AlliancePartnerExportRequest request = new AlliancePartnerExportRequest(Arrays.asList());
        assertNotNull(request);
        assertTrue(request.getAlliancePartnerIds().isEmpty());
    }

    @Test
    void testConstructorWithIds() {
        List<Integer> ids = Arrays.asList(1, 2, 3);
        AlliancePartnerExportRequest request = new AlliancePartnerExportRequest(ids);
        assertNotNull(request);
        assertEquals(3, request.getAlliancePartnerIds().size());
        assertTrue(request.getAlliancePartnerIds().containsAll(ids));
    }

    @Test
    void testGetAlliancePartnerIds() {
        List<Integer> ids = Arrays.asList(5, 10, 15);
        AlliancePartnerExportRequest request = new AlliancePartnerExportRequest(ids);
        assertEquals(ids, request.getAlliancePartnerIds());
    }

    @Test
    void testSetAlliancePartnerIds() {
        AlliancePartnerExportRequest request = new AlliancePartnerExportRequest(null);
        List<Integer> ids = Arrays.asList(20, 30);
        request.setAlliancePartnerIds(ids);
        assertEquals(ids, request.getAlliancePartnerIds());
    }

    @Test
    void testNoArgsConstructor() {
        AlliancePartnerExportRequest request = new AlliancePartnerExportRequest();
        assertNotNull(request);
    }
}
