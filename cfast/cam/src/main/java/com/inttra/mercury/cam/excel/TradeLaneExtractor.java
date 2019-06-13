package com.inttra.mercury.cam.excel;

import com.google.common.base.Strings;
import com.inttra.atlantida.helper.ErrorString;
import com.inttra.mercury.cam.core.model.Continent;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static com.inttra.atlantida.helper.ErrorString.wrap;

public class TradeLaneExtractor {
    private static final String INTRA_PREFIX = "Intra";
    private static final String KEY_SEPARATOR = "-";

    public Optional<String> extract(String tradeLane, List<ErrorString> errors) {
        if(Strings.isNullOrEmpty(tradeLane)) {
            errors.add(wrap(ExcelErrorMessages.INVALID_TRADELANE, tradeLane));
            return Optional.empty();
        }

        String[] continents = tradeLane.split(KEY_SEPARATOR);

        if (continents.length != 2) {
            errors.add(wrap(ExcelErrorMessages.INVALID_TRADELANE, tradeLane));
            return Optional.empty();
        }
        String first = continents[0].trim();
        String second = continents[1].trim();
        Optional<String> origin;
        Optional<String> destination;
        if (first.equals(INTRA_PREFIX)) {
            origin = mapContinentToCode(second);
            destination = mapContinentToCode(second);
        } else {
            origin = mapContinentToCode(first);
            destination = mapContinentToCode(second);
        }

        if (!origin.isPresent() || !destination.isPresent()) {
            errors.add(wrap(ExcelErrorMessages.INVALID_TRADELANE, tradeLane));
            return Optional.empty();
        }
        return Optional.of(origin.get() + KEY_SEPARATOR + destination.get());
    }

    private Optional<String> mapContinentToCode(String continent) {
        return Stream.of(Continent.values())
                .filter(con -> con.getTitle().equals(continent))
                .findFirst()
                .map(Continent::name);
    }
}