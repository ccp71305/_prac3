package com.inttra.mercury.booking.carrierrule.service;

import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import java.util.List;
import java.util.Set;

public interface OptionalValidationsService {
    List<OptionalValidation> getOptionalValidations(String companyId);
    Set<String> listOptionalValidations(String carrierId);

    

}
