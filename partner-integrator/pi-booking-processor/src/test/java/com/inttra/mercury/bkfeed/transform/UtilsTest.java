package com.inttra.mercury.bkfeed.transform;

import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public class UtilsTest {

    @Before
    public void setUp() throws Exception {
    }

    @Test
    public void getDateFormat() {
        Assert.assertEquals(DateFormat.CCYYMMDD, Utils.getDateFormat(PIDateFormatValues.CCYYMMDD));
        Assert.assertEquals(DateFormat.CCYYMMDDHHMM, Utils.getDateFormat(PIDateFormatValues.CCYYMMDDHHMM));
        Assert.assertEquals(DateFormat.CCYYMMDDHHMMSS, Utils.getDateFormat(PIDateFormatValues.CCYYMMDDHHMMSS));
    }
}