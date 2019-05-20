package com.inttra.mercury.bkfeed.transform;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class ExportBRHelperTest {

    private BookingRequestContract bookingRequestContract;

    @Before
    public void setUp() throws Exception {
    }

    @Test
    public void getDistinctReferencesTest() {
        BRReference reference1 = BRReference.builder().referenceType(BRReferenceType.BookingNumber).referenceValue("BOOKING_NUMBER").build();
        BRReference reference2 = BRReference.builder().referenceType(BRReferenceType.BookingNumber).referenceValue("BOOKING_NUMBER").build();
        BRReference reference3 = BRReference.builder().referenceType(BRReferenceType.BookingNumber).referenceValue("BOOKING_NUMBER").dateFormat(DateFormat.CCYYMMDD).build();

        List<BRReference> brReferenceList = ExportBRHelper.getDistinctReferences(Arrays.asList(reference1, reference2, reference3));
        Assert.assertNotNull(brReferenceList);
        Assert.assertEquals(2, brReferenceList.size());
    }
}