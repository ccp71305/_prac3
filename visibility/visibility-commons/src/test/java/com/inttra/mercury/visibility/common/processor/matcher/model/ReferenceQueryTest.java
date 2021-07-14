package com.inttra.mercury.visibility.common.processor.matcher.model;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ReferenceQueryTest {
    private String result = "{\n" +
            "  \"bool\" : {\n" +
            "    \"must\" : [\n" +
            "      {\n" +
            "        \"range\" : {\n" +
            "          \"lastModifiedDateUtc\" : {\n" +
            "            \"from\" : \"now-400d/d\",\n" +
            "            \"to\" : \"now/d\",\n" +
            "            \"include_lower\" : true,\n" +
            "            \"include_upper\" : true,\n" +
            "            \"boost\" : 1.0\n" +
            "          }\n" +
            "        }\n" +
            "      },\n" +
            "      {\n" +
            "        \"match\" : {\n" +
            "          \"carrierId\" : {\n" +
            "            \"query\" : \"101\",\n" +
            "            \"operator\" : \"AND\",\n" +
            "            \"prefix_length\" : 0,\n" +
            "            \"max_expansions\" : 50,\n" +
            "            \"fuzzy_transpositions\" : true,\n" +
            "            \"lenient\" : false,\n" +
            "            \"zero_terms_query\" : \"NONE\",\n" +
            "            \"auto_generate_synonyms_phrase_query\" : true,\n" +
            "            \"boost\" : 1.0\n" +
            "          }\n" +
            "        }\n" +
            "      },\n" +
            "      {\n" +
            "        \"bool\" : {\n" +
            "          \"should\" : [\n" +
            "            {\n" +
            "              \"match\" : {\n" +
            "                \"carrierReferenceNumber\" : {\n" +
            "                  \"query\" : \"carrier-ref\",\n" +
            "                  \"operator\" : \"OR\",\n" +
            "                  \"prefix_length\" : 0,\n" +
            "                  \"max_expansions\" : 50,\n" +
            "                  \"fuzzy_transpositions\" : true,\n" +
            "                  \"lenient\" : false,\n" +
            "                  \"zero_terms_query\" : \"NONE\",\n" +
            "                  \"auto_generate_synonyms_phrase_query\" : true,\n" +
            "                  \"boost\" : 1.0\n" +
            "                }\n" +
            "              }\n" +
            "            },\n" +
            "            {\n" +
            "              \"match\" : {\n" +
            "                \"billOfLadingNumbers\" : {\n" +
            "                  \"query\" : \"bl-ref\",\n" +
            "                  \"operator\" : \"OR\",\n" +
            "                  \"prefix_length\" : 0,\n" +
            "                  \"max_expansions\" : 50,\n" +
            "                  \"fuzzy_transpositions\" : true,\n" +
            "                  \"lenient\" : false,\n" +
            "                  \"zero_terms_query\" : \"NONE\",\n" +
            "                  \"auto_generate_synonyms_phrase_query\" : true,\n" +
            "                  \"boost\" : 1.0\n" +
            "                }\n" +
            "              }\n" +
            "            }\n" +
            "          ],\n" +
            "          \"adjust_pure_negative\" : true,\n" +
            "          \"boost\" : 1.0\n" +
            "        }\n" +
            "      }\n" +
            "    ],\n" +
            "    \"adjust_pure_negative\" : true,\n" +
            "    \"boost\" : 1.0\n" +
            "  }\n" +
            "}";
    @Test
    public void bookingReferenceQuery() throws Exception{
        ReferenceQuery bookingQuery = new ReferenceQuery(ElasticsearchTypeName.Booking);
        bookingQuery.addCarrierRef("carrier-ref");
        bookingQuery.addBillOfLadingRef("bl-ref");
        String query =  bookingQuery.getReferenceQuery("101").toString();
        assertTrue(query.contains("lastModifiedDateUtc"));
        assertTrue(query.contains("carrierId"));
        assertTrue(query.contains("carrierReferenceNumber"));
        assertTrue(query.contains("billOfLadingNumbers"));
        assertTrue(query.contains("carrier-ref"));
        assertTrue(query.contains("bl-ref"));
        assertTrue(query.contains("101"));
    }

    @Test
    public void bookingQueryWithoutReferences() throws Exception{
        ReferenceQuery bookingQuery = new ReferenceQuery(ElasticsearchTypeName.Booking);
        String query =  bookingQuery.getReferenceQuery("101").toString();
        assertTrue(query.contains("lastModifiedDateUtc"));
        assertTrue(query.contains("carrierId"));
        assertTrue(query.contains("101"));

        assertFalse(query.contains("carrierReferenceNumber"));
        assertFalse(query.contains("billOfLadingNumbers"));
        assertFalse(query.contains("carrier-ref"));
        assertFalse(query.contains("bl-ref"));
    }

    @Test
    public void bookingQueryNullReferences() throws Exception{
        ReferenceQuery bookingQuery = new ReferenceQuery(ElasticsearchTypeName.Booking);
        bookingQuery.addCarrierRef(null);
        String query =  bookingQuery.getReferenceQuery("101").toString();
        assertTrue(query.contains("lastModifiedDateUtc"));
        assertTrue(query.contains("carrierId"));
        assertTrue(query.contains("101"));

        assertFalse(query.contains("carrierReferenceNumber"));
        assertFalse(query.contains("billOfLadingNumbers"));
        assertFalse(query.contains("carrier-ref"));
        assertFalse(query.contains("bl-ref"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void bookingQueryInvalidCarrierId() throws Exception{
        ReferenceQuery bookingQuery = new ReferenceQuery(ElasticsearchTypeName.Booking);
        bookingQuery.addCarrierRef(null);
        String query =  bookingQuery.getReferenceQuery("").toString();
    }
}
