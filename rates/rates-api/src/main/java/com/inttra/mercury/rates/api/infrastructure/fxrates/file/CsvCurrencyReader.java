package com.inttra.mercury.rates.api.infrastructure.fxrates.file;

import com.inttra.mercury.rates.api.infrastructure.fxrates.FxRate;
import com.inttra.mercury.rates.api.infrastructure.fxrates.FxRatesConfig;
import com.inttra.mercury.rates.commons.domain.model.Currency;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
public class CsvCurrencyReader {
    private static final LocalDate TIMESTAMP = LocalDate.of(2017, 7, 30);
    private static final String CURRENCY_CODE_COLUMN = "Currency Code";
    private static final String CURRENCY_NAME_COLUMN = "Currency Name";
    private static final String UNITS_PER_USD_COLUMN = "Units per USD";
    private static final String USD_PER_UNIT_COLUMN = "USD per Unit";

    FxRatesConfig readFxRatesConfig(String path) throws IOException {
        CSVFormat csvFormat = CSVFormat.TDF.withCommentMarker('#')
                .withHeader(CURRENCY_CODE_COLUMN, CURRENCY_NAME_COLUMN,
                        UNITS_PER_USD_COLUMN, USD_PER_UNIT_COLUMN)
                .withFirstRecordAsHeader()
                .withIgnoreEmptyLines()
                .withIgnoreHeaderCase()
                .withTrim();
        InputStream resourceAsStream = getClass().getClassLoader().getResourceAsStream(path);
        CSVParser csvRecords = csvFormat.parse(new InputStreamReader(resourceAsStream, "UTF-8"));

        List<FxRate> rateList = new ArrayList<>();
        for (CSVRecord record : csvRecords) {
            Optional<FxRate> fxRate = fxRateFrom(record);
            fxRate.ifPresent(rateList::add);
        }

        return FxRatesConfig.builder()
                .fxRates(rateList)
                .baseCurrency(Currency.USD)
                .timestamp(TIMESTAMP.atStartOfDay())
                .build();
    }

    private Optional<FxRate> fxRateFrom(CSVRecord record) {
        Optional<Currency> currencyOrEmpty = currencyFrom(record.get(CURRENCY_CODE_COLUMN));
        return currencyOrEmpty
                .map(currency ->
                        FxRate.builder()
                                .currency(currency)
                                .unitsPerUsd(Double.parseDouble(record.get(UNITS_PER_USD_COLUMN)))
                                .usdPerUnit(Double.parseDouble(record.get(USD_PER_UNIT_COLUMN)))
                                .build()
                );
    }

    private Optional<Currency> currencyFrom(String currencyCode) {
        try {
            return Optional.of(Currency.valueOf(currencyCode.toUpperCase()));
        } catch (IllegalArgumentException ex) {
            log.info("Currency code " + currencyCode + " from static file not recognized.");
            return Optional.empty();
        }
    }
}
