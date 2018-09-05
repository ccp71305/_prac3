package com.inttra.mercury.rates.api.infrastructure.fxrates;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

class CsvCurrencyReader {
    FxRatesConfig readFxRatesConfig(String path) throws IOException {
        CSVFormat csvFormat = CSVFormat.TDF.withCommentMarker('#')
                .withHeader(FxRate.CURRENCY_CODE, FxRate.CURRENCY_NAME,
                        FxRate.UNITS_PER_USD, FxRate.USD_PER_UNIT)
                .withFirstRecordAsHeader()
                .withIgnoreEmptyLines()
                .withIgnoreHeaderCase()
                .withTrim();
        InputStream resourceAsStream = getClass().getClassLoader().getResourceAsStream(path);
        CSVParser csvRecords = csvFormat.parse(new InputStreamReader(resourceAsStream, "UTF-8"));

        List<FxRate> rateList = new ArrayList<>();
        for (CSVRecord record : csvRecords) {
            FxRate fxRate = FxRate.from(record);
            rateList.add(fxRate);
        }
        return FxRatesConfig.builder()
                .fxRateList(rateList)
                .build();
    }
}
