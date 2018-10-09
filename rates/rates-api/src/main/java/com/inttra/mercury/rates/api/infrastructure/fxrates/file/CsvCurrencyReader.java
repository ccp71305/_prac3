package com.inttra.mercury.rates.api.infrastructure.fxrates.file;

import com.inttra.mercury.rates.api.infrastructure.fxrates.FxRate;
import com.inttra.mercury.rates.api.infrastructure.fxrates.FxRatesConfig;
import com.inttra.mercury.rates.commons.domain.model.Currency;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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
            FxRate fxRate = fxRateFrom(record);
            rateList.add(fxRate);
        }
        return FxRatesConfig.builder()
                .fxRates(rateList)
                .baseCurrency(Currency.USD)
                .timestamp(TIMESTAMP.atStartOfDay())
                .build();
    }

    private FxRate fxRateFrom(CSVRecord record) {
        return FxRate.builder()
                .currency(Currency.valueOf(record.get(CURRENCY_CODE_COLUMN)))
                .unitsPerUsd(Double.parseDouble(record.get(UNITS_PER_USD_COLUMN)))
                .usdPerUnit(Double.parseDouble(record.get(USD_PER_UNIT_COLUMN)))
                .build();
    }
}
