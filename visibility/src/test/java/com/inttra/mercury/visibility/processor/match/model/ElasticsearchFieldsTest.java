package com.inttra.mercury.visibility.processor.match.model;

import com.inttra.mercury.visibility.model.containerEvent.ReferenceType;
import org.junit.Test;

import static org.junit.Assert.*;

public class ElasticsearchFieldsTest {

    @Test
    public void getBooking() {
        ElasticsearchFields elasticsearchFields = ElasticsearchFields.getFields(ElasticsearchIndex.booking);
        assertEquals("carrierReferenceNumber", elasticsearchFields.getReference(ReferenceType.CarrierBookingReference));
    }

    @Test
    public void getSi() {
        ElasticsearchFields elasticsearchFields = ElasticsearchFields.getFields(ElasticsearchIndex.si);
        assertEquals("carrierBookingNumbers", elasticsearchFields.getReference(ReferenceType.CarrierBookingReference));
    }

    @Test
    public void getBl() {
        ElasticsearchFields elasticsearchFields = ElasticsearchFields.getFields(ElasticsearchIndex.bl);
        assertEquals("carrierBookingNumbers", elasticsearchFields.getReference(ReferenceType.CarrierBookingReference));
    }

    @Test(expected = IllegalArgumentException.class)
    public void geNull() {
        ElasticsearchIndex elasticsearchIndex = null;
        ElasticsearchFields elasticsearchFields = ElasticsearchFields.getFields(elasticsearchIndex);
        fail("Did not throw exception");
    }
}
