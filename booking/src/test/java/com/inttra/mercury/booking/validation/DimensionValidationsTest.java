package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.carrierrule.model.ValidationType;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Dimension;
import com.inttra.mercury.booking.model.Common.Types.DimensionType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.OutOfGaugeDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;

public class DimensionValidationsTest {
    private BookingRequestContract bookingRequestContract;
    private DimensionValidations dimensionValidations;
    private final String ERROR_KEY = "102030";
    
    @BeforeEach
    public void setUp() {
        bookingRequestContract = new BookingRequestContract();
        dimensionValidations = new DimensionValidations();
    }
    
    @Test
    public void testMissingDimensionField(){
        // missing one or more of length, width, height fields
        bookingRequestContract.setPackageDetails(createPackageDetails(this::outOfGaugeWithMissingDimensions));
        List<ValidationError> errors = dimensionValidations.validateDimensions(bookingRequestContract, null);
        assertValidationErrors(errors);
    }
    
    @Test
    public void testMissingDimensionValue(){
        // missing one or more of length, width, height field values
        bookingRequestContract.setPackageDetails(createPackageDetails(this::outOfGaugeWithMissingDimensionValues));
        List<ValidationError> errors = dimensionValidations.validateDimensions(bookingRequestContract, null);
        assertValidationErrors(errors);
    }
    
    @Test
    public void testMissingDimensionType(){
        // missing UOM
        bookingRequestContract.setPackageDetails(createPackageDetails(this::outOfGaugeWithMissingUOM));
        List<ValidationError> errors = dimensionValidations.validateDimensions(bookingRequestContract, null);
        assertValidationErrors(errors);
    }
    
    private void assertValidationErrors(List<ValidationError> errors) {
        assertThat(errors).isNotEmpty();
        assertThat(errors.stream().
            filter(o-> o !=null && o.getValidationType() != null)
            .allMatch(o-> o.getValidationType().equalsIgnoreCase(ValidationType.ERROR.getValidationType())));
        assertThat(errors.get(0).getKey()).isEqualTo(ERROR_KEY);
    }
    
    @Test
    public void testValidOutOfGaugeDimensions(){
        // all good
        bookingRequestContract.setPackageDetails(createPackageDetails(this::completeOutOfGaugeDetails));
        List<ValidationError> errors = dimensionValidations.validateDimensions(bookingRequestContract, null);
        assertThat(errors).isEmpty();
    }
    
    private List<PackageDetails> createPackageDetails(OutOfGaugeDetailsSupplier supplier){
        List<PackageDetails> packageDetailsList = new ArrayList<>();
        PackageDetails pd = new PackageDetails();
        pd.setOutOfGaugeDetails(supplier.get());
        packageDetailsList.add(pd);
        return packageDetailsList;
    }
    
    private OutOfGaugeDetails outOfGaugeWithMissingDimensions(){
        return OutOfGaugeDetails.builder()
            .length(Dimension.builder().type(DimensionType.Feet).value(12.02).build())
            .width(Dimension.builder().type(DimensionType.Feet).value(10.02).build())
            .build();
    }
    
    private OutOfGaugeDetails outOfGaugeWithMissingDimensionValues() {
        return OutOfGaugeDetails.builder()
            .length(Dimension.builder().type(DimensionType.Feet).value(12.02).build())
            .width(Dimension.builder().type(DimensionType.Feet).value(10.02).build())
            .height(Dimension.builder().type(DimensionType.Feet).build())
            .build();
    }
    
    private OutOfGaugeDetails outOfGaugeWithMissingUOM(){
        return OutOfGaugeDetails.builder()
            .length(Dimension.builder().value(12.02).build())
            .width(Dimension.builder().type(DimensionType.Feet).value(10.02).build())
            .height(Dimension.builder().type(DimensionType.Feet).value(7.07).build())
            .build();
    }
    
    private OutOfGaugeDetails completeOutOfGaugeDetails(){
        return OutOfGaugeDetails.builder()
            .length(Dimension.builder().type(DimensionType.Feet).value(12.02).build())
            .width(Dimension.builder().type(DimensionType.Feet).value(10.02).build())
            .height(Dimension.builder().type(DimensionType.Feet).value(7.07).build())
            .build();
    }
    
    @FunctionalInterface
    public interface OutOfGaugeDetailsSupplier{
        OutOfGaugeDetails get();
    }
}
