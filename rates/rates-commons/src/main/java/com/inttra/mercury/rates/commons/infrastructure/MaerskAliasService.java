package com.inttra.mercury.rates.commons.infrastructure;

import java.util.Optional;

public interface MaerskAliasService {
    Optional<String> getUnlocCodeByAlias(String unlocCode);

    Optional<String> getChargeCodeDescription(String chargeCode);

    Optional<String> getContainerCode(String containerCode);

    Optional<String> getMoveType(String moveType);

    Optional<String> getRateBasis(String rateBasis);

    Optional<String> getTradeCodeName(String tradeLaneCode);
}
