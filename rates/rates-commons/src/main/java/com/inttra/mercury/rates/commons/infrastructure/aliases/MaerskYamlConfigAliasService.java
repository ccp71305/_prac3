package com.inttra.mercury.rates.commons.infrastructure.aliases;

import com.google.inject.Inject;
import com.inttra.mercury.rates.commons.infrastructure.CarrierBindings;
import com.inttra.mercury.rates.commons.infrastructure.MaerskAliasService;
import org.apache.commons.lang3.StringUtils;

import javax.inject.Singleton;
import java.util.Optional;

@Singleton
public class MaerskYamlConfigAliasService implements MaerskAliasService {
    private static final String WHITESPACE_REGEX = "\\s+";
    private MaerskAliasConfig config;

    @Inject
    public MaerskYamlConfigAliasService(@CarrierBindings.MaerskSpecific MaerskAliasConfig config) {
        this.config = config;
    }

    @Override
    public Optional<String> getUnlocCodeByAlias(String unlocCode) {
        return Optional.ofNullable(config.getLocationToUnlocCode().get(unlocCode));
    }

    @Override
    public Optional<String> getChargeCodeDescription(String chargeCode) {
        return Optional.ofNullable(config.getChargeCodeToDescription().get(chargeCode));
    }

    @Override
    public Optional<String> getContainerCode(String containerCode) {
        return Optional.ofNullable(config.getContainerCodeToInttraCode().get(containerCode));
    }

    @Override
    public Optional<String> getMoveType(String moveType) {
        if (StringUtils.isBlank(moveType)) {
            return Optional.empty();
        }
        String normalisedMoveType = moveType
                .replaceAll(WHITESPACE_REGEX, StringUtils.EMPTY)
                .toUpperCase();
        return Optional.ofNullable(config.getMoveTypeToInttraMoveType().get(normalisedMoveType));
    }

    @Override
    public Optional<String> getRateBasis(String rateBasis) {
        if (StringUtils.isBlank(rateBasis)) {
            return Optional.empty();
        }
        String rateBasisUpperCase = rateBasis.toUpperCase();
        return Optional.ofNullable(config.getRateBasisToInttraRateBasis().get(rateBasisUpperCase));
    }

    @Override
    public Optional<String> getTradeCodeName(String tradeLaneCode) {
        return Optional.ofNullable(config.getRouteCodeToTradeLaneName().get(tradeLaneCode));
    }
}
