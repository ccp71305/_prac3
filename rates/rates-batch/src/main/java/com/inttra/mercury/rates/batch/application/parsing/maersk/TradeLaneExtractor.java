package com.inttra.mercury.rates.batch.application.parsing.maersk;

import com.google.inject.Singleton;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Singleton
public class TradeLaneExtractor {
    private static final Pattern TRADE_LANE_PATTERN = Pattern.compile("(?<=_(MAEU|SAFM)_)(.*?)(?=_)");

    public Optional<String> extractTradeLaneFromFileName(String fileName) {
        Matcher tradeLaneMatcher = TRADE_LANE_PATTERN.matcher(fileName);

        if (tradeLaneMatcher.find()) {
            return Optional.of(tradeLaneMatcher.group(0));
        }

        return Optional.empty();
    }
}
