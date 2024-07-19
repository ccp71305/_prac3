package com.inttra.mercury.booking.model.Common.Artifacts;

import java.util.List;

import jakarta.validation.Valid;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.validation.TestContract;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.validation.ValidationSupport;
import com.inttra.mercury.util.CollectionSupport;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

public class CountryTest {


    @Test
    public void testCountryNameSize() throws Exception {
    	
        Country country = new Country();
        country.setCountryName(TestSupport.genRandomString("COUNTRY_", 71));

    	Location location = new Location();
    	location.setLocationType(LocationType.PlaceOfReceipt);
    	location.setCountry(country);
    	
        CountryTestContract contract = new CountryTestContract(CollectionSupport.list(location));
        
        ValidationContext context = Mockito.mock(ValidationContext.class);
        Mockito.when(context.getLocale()).thenCallRealMethod();
        
        List<ValidationError> errors = ValidationSupport.mustBeJsr303Valid(contract, context);
        errors.forEach(x -> x.calcMessage(contract, context));
        
        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getCode(), Country.ERROR_999990);
        Assert.assertTrue(errors.get(0).getMessage().contains("Country Name cannot exceed 70"));
        
    }

    @Data
    @AllArgsConstructor
    @EqualsAndHashCode(callSuper = true)
    public static class CountryTestContract extends TestContract {
    	
    	@Valid
    	private List<Location> locations;
    }
    
}
