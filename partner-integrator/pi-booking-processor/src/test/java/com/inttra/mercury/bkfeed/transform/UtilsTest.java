package com.inttra.mercury.bkfeed.transform;

import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class UtilsTest {

    @BeforeEach
    public void setUp() throws Exception {
    }

    @Test
    public void getDateFormat() {
        Assertions.assertEquals(DateFormat.CCYYMMDD, Utils.getDateFormat(PIDateFormatValues.CCYYMMDD));
        Assertions.assertEquals(DateFormat.CCYYMMDDHHMM, Utils.getDateFormat(PIDateFormatValues.CCYYMMDDHHMM));
        Assertions.assertEquals(DateFormat.CCYYMMDDHHMMSS, Utils.getDateFormat(PIDateFormatValues.CCYYMMDDHHMMSS));
    }
}
