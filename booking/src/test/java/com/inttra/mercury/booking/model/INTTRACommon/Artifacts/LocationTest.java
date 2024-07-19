package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import java.util.List;

import jakarta.validation.Valid;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.validation.TestContract;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.validation.ValidationSupport;
import com.inttra.mercury.util.CollectionSupport;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

public class LocationTest {

    @Test
    public void testCityMaxLength() throws Exception {
    	
    	Location location = new Location();
    	location.setLocationType(LocationType.PlaceOfReceipt);
    	location.setCity(TestSupport.genRandomString("CITY_", 299));
    	
        LocationTestContract contract = new LocationTestContract(CollectionSupport.list(location));
        
        ValidationContext context = Mockito.mock(ValidationContext.class);
        Mockito.when(context.getLocale()).thenCallRealMethod();
        
        List<ValidationError> errors = ValidationSupport.mustBeJsr303Valid(contract, context);
        errors.forEach(x -> x.calcMessage(contract, context));
        
        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getCode(), Location.ERROR_999990);
        Assert.assertTrue(errors.get(0).getMessage().contains("City cannot exceed 256"));
    }

    @Test
    public void testSubdivisionMaxLength() throws Exception {
    	Location location = new Location();
    	location.setLocationType(LocationType.PlaceOfReceipt);
    	location.setSubdivision(TestSupport.genRandomString("SUBDIVISION_", 299));
    	
        LocationTestContract contract = new LocationTestContract(CollectionSupport.list(location));
        
        ValidationContext context = Mockito.mock(ValidationContext.class);
        Mockito.when(context.getLocale()).thenCallRealMethod();
        
        List<ValidationError> errors = ValidationSupport.mustBeJsr303Valid(contract, context);
        errors.forEach(x -> x.calcMessage(contract, context));
        
        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getCode(), Location.ERROR_999990);
        Assert.assertTrue(errors.get(0).getMessage().contains("Subdivision cannot exceed 70"));
    }
    
    @Data
    @AllArgsConstructor
    @EqualsAndHashCode(callSuper = true)
    public static class LocationTestContract extends TestContract {
    	
    	@Valid
    	private List<Location> locations;
    }


}