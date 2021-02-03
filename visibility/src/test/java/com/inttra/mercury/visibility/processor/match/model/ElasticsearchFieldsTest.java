package com.inttra.mercury.visibility.processor.match.model;

import org.junit.Test;

import static org.junit.Assert.*;

public class ElasticsearchFieldsTest {

    @Test
    public void getBooking() {
        ElasticsearchFields elasticsearchFields = ElasticsearchFields.getFields(ElasticsearchIndex.booking);
        assertEquals("carrierReferenceNumber", elasticsearchFields.getCarrierReference());
    }

    @Test
    public void getSi() {
        ElasticsearchFields elasticsearchFields = ElasticsearchFields.getFields(ElasticsearchIndex.si);
        assertEquals("carrierBookingNumbers", elasticsearchFields.getCarrierReference());
    }

    @Test
    public void getBl() {
        ElasticsearchFields elasticsearchFields = ElasticsearchFields.getFields(ElasticsearchIndex.bl);
        assertEquals("carrierBookingNumbers", elasticsearchFields.getCarrierReference());
    }

    @Test(expected = IllegalArgumentException.class)
    public void geNull() {
        ElasticsearchIndex elasticsearchIndex = null;
        ElasticsearchFields elasticsearchFields = ElasticsearchFields.getFields(elasticsearchIndex);
        fail("Did not throw exception");
    }
}
