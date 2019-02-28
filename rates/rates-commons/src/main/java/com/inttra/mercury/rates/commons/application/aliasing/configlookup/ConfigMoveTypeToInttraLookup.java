package com.inttra.mercury.rates.commons.application.aliasing.configlookup;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.application.aliasing.MoveTypeToInttraLookup;
import com.inttra.mercury.rates.commons.application.aliasing.config.MoveTypeToInttraConfig;
import org.apache.commons.lang3.StringUtils;

import java.util.Optional;

import static org.apache.commons.lang3.StringUtils.isBlank;

@Singleton
public class ConfigMoveTypeToInttraLookup implements MoveTypeToInttraLookup {
    private static final String WHITESPACE_REGEX = "\\s+";
    private final MoveTypeToInttraConfig config;

    @Inject
    public ConfigMoveTypeToInttraLookup(MoveTypeToInttraConfig config) {
        this.config = config;
    }

    @Override
    public Optional<String> lookupInttraMoveType(String moveType) {
        if (isBlank(moveType)) {
            return Optional.empty();
        }
        String normalisedMoveType = moveType
                .replaceAll(WHITESPACE_REGEX, StringUtils.EMPTY)
                .toUpperCase();
        return Optional.ofNullable(config.getMoveTypeToInttra().get(normalisedMoveType));
    }
}
