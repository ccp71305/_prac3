package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Dimension;
import com.inttra.mercury.booking.model.Common.Types.DimensionType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.OutOfGaugeDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.util.MessageSupport;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Applies for OutOfGaugeDimensions and TransportableUnitDimensions segments in Inbound EDI files
 */
@NoArgsConstructor
public class DimensionValidations {
    static final String ERROR_102030 = "102030";
    private static final MessageSupport messages = new MessageSupport("DimensionValidations");
    
    public List<ValidationError> validateDimensions(BookingRequestContract contract, ValidationContext context){
        List<ValidationError> errors = new ArrayList<>();
        List<PackageDetails> packageDetails = contract.getPackageDetails();
        boolean invalidDimensions = packageDetails.stream().anyMatch(pd -> checkForInvalidDimensions(pd.getOutOfGaugeDetails()));
        if(invalidDimensions){
            errors.add(ValidationError.builder(messages, ERROR_102030).build());
        }
        return errors;
    }
    
    private boolean checkForInvalidDimensions(OutOfGaugeDetails outOfGaugeDetails) {
        if(outOfGaugeDetails != null) {
            Dimension length = outOfGaugeDetails.getLength();
            Dimension width = outOfGaugeDetails.getWidth();
            Dimension height = outOfGaugeDetails.getHeight();
            return length == null || width == null || height == null
                || checkDimensionType(length)
                || checkDimensionType(width)
                || checkDimensionType(height);
        }
        return false;
    }
    
    private boolean checkDimensionType(Dimension dim){
        DimensionType type = dim.getType();
        Double value = dim.getValue();
        return type == null || value == null;
    }
}
