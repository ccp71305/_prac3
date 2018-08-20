package com.inttra.mercury.rates.infrastructure;

import java.util.Optional;

public interface  AliasService {
    Optional<Integer> getCompanyIdByName(String name);

    Optional<String> getUnlocCodeByAlias(String unlocCode);

    Optional<String> getChargeCodeDescription(String chargeCode);

    Optional<String> getContainerCode(String containerCode);
}
