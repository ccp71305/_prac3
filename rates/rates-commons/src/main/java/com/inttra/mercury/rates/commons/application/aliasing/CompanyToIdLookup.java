package com.inttra.mercury.rates.commons.application.aliasing;

import java.util.Optional;

public interface CompanyToIdLookup {

    Optional<Integer> lookupCompanyId(String companyName);
}
