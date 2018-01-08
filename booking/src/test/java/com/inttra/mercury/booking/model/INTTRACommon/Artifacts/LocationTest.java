package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationRule;
import com.inttra.mercury.booking.validation.ValidationSupport;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;
import javax.validation.constraints.Size;

public class LocationTest {

    @Data
    @EqualsAndHashCode(callSuper = true)
    private static final class TestSize extends Location {
        @Size(max = 256)
        private String size;
    }

    @Test
    public void testCityMaxLength() throws Exception {
        ValidationContext validationContext = Mockito.mock(ValidationContext.class);
        ValidationRule validationRule = ValidationSupport::mustBeJsr303Valid;

        TestSize cityTooLong = new TestSize();
        Location location = new Location();
        cityTooLong.setSize("1234567812345678123456781234567812345678123456781234567812345678123456781234567812345678123456781234567812345678123456781234567812345678123456781234567812345678123456781234567812345678123456781234567812345678123456781234567812345678123456781234567812345678X");
        Assert.assertEquals(location.getCity().length(),256);
    }

    @Test
    public void testSubdivisionMaxLength() throws Exception {
    }

    @Test
    public void testCountryMaxLength() throws Exception {
    }

}