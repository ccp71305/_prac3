package com.inttra.mercury.visibility.common.processor.matcher.model;

import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public class ElasticsearchFieldsTest {

    @Test
    public void getBooking() {
        ElasticsearchFields elasticsearchFields = ElasticsearchFields.getFields(ElasticsearchTypeName.Booking);
        assertEquals("carrierReferenceNumber", elasticsearchFields.getReference(ReferenceType.CarrierBookingReference));
    }

    @Test
    public void getSi() {
        ElasticsearchFields elasticsearchFields = ElasticsearchFields.getFields(ElasticsearchTypeName.si);
        assertEquals("carrierBookingNumbers", elasticsearchFields.getReference(ReferenceType.CarrierBookingReference));
    }

    @Test
    public void getBl() {
        ElasticsearchFields elasticsearchFields = ElasticsearchFields.getFields(ElasticsearchTypeName.bl);
        assertEquals("carrierBookingNumbers", elasticsearchFields.getReference(ReferenceType.CarrierBookingReference));
    }

    @Test(expected = IllegalArgumentException.class)
    public void geNull() {
        ElasticsearchTypeName elasticsearchTypeName = null;
        ElasticsearchFields elasticsearchFields = ElasticsearchFields.getFields(elasticsearchTypeName);
        fail("Did not throw exception");
    }
}
