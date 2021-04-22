package com.inttra.mercury.visibility.common.processor.matcher;

import org.apache.commons.lang3.StringUtils;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class ReferenceQueryBuilderTest {
    @Test
    public void createSearchQueryWithoutReferences() {
        ReferenceQueryBuilder referenceQueryBuilder = new ReferenceQueryBuilder();
        String query = referenceQueryBuilder.buildSearchQuery("101").toString();

        assertEquals(3, StringUtils.countMatches(query, "carrierId"));
        assertEquals(3, StringUtils.countMatches(query, "101"));

        assertFalse(query.contains("carrierReferenceNumber"));
        assertFalse(query.contains("billOfLadingNumbers"));

    }

    @Test
    public void createSearchQueryWithReferences() {
        ReferenceQueryBuilder referenceQueryBuilder = new ReferenceQueryBuilder();
        referenceQueryBuilder.addCarrierRef("ref#");
        String query = referenceQueryBuilder.buildSearchQuery("101").toString();

        assertEquals(1, StringUtils.countMatches(query, "carrierReferenceNumber"));
        assertEquals(2, StringUtils.countMatches(query, "carrierBookingNumbers"));
        assertEquals(3, StringUtils.countMatches(query, "ref#"));
    }

    @Test
    public void createSearchQueryWithInvalidReferences() {
        ReferenceQueryBuilder referenceQueryBuilder = new ReferenceQueryBuilder();
        referenceQueryBuilder.addCarrierRef("");
        String query = referenceQueryBuilder.buildSearchQuery("101").toString();

        assertEquals(0, StringUtils.countMatches(query, "carrierReferenceNumber"));
        assertEquals(0, StringUtils.countMatches(query, "carrierBookingNumbers"));
        assertEquals(0, StringUtils.countMatches(query, "ref#"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void createSearchQueryWithInvalidCarrier() {
        ReferenceQueryBuilder referenceQueryBuilder = new ReferenceQueryBuilder();
        referenceQueryBuilder.addCarrierRef("");
        String query = referenceQueryBuilder.buildSearchQuery("").toString();
    }
}
