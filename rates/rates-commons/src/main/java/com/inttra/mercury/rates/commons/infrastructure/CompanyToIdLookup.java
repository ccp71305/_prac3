package com.inttra.mercury.rates.commons.infrastructure;

import java.util.Optional;

public interface CompanyToIdLookup {

    Optional<Integer> lookupCompanyId(String companyName);
}
