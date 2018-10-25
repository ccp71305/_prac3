package com.inttra.mercury.rates.batch.application.parsing.maersk;

import com.inttra.mercury.rates.batch.infrastructure.utils.PeekableScanner;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import org.apache.commons.lang3.StringUtils;

import java.io.Closeable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Queue;

public class CsvReader implements Closeable, Iterator<UnresolvedRate> {
    private final Queue<UnresolvedRate> unresolvedRatesQueue = new LinkedList<>();
    private final CsvRecordToUnresolvedRateMapper mapper = new CsvRecordToUnresolvedRateMapper();

    private final PeekableScanner scanner;
    private final CsvRecordFactory csvRecordFactory;

    CsvReader(CsvHeader csvHeader, PeekableScanner scanner) {
        Objects.requireNonNull(csvHeader, "csvHeader");
        Objects.requireNonNull(scanner, "scanner");

        this.scanner = scanner;
        this.csvRecordFactory = new CsvRecordFactory(csvHeader);
    }

    private List<UnresolvedRate> readNextBatchOfRates() {
        List<CsvRecord> csvRecords = new ArrayList<>();

        while (scanner.hasNextLine()) {
            String rawRecord = scanner.peekLine();
            if (StringUtils.isBlank(rawRecord)) {
                scanner.nextLine();
                continue;
            }

            Result<CsvRecord> csvRecordOrError = csvRecordFactory.fromString(rawRecord);
            if (csvRecordOrError.isFailure()) {
                throw new RuntimeException("Cannot parse CSV file due to not being able to parse to CSVRecord: "
                        + csvRecordOrError.getErrorString());
            }
            CsvRecord csvRecord = csvRecordOrError.get();

            Optional<CsvRecord> lastEntryOrEmpty = lastEntryOf(csvRecords);
            if (lastEntryOrEmpty.isPresent() && haveDifferentKeys(lastEntryOrEmpty.get(), csvRecord)) {
                break;
            }

            csvRecords.add(csvRecord);
            scanner.nextLine();
        }

        return mapper.map(csvRecords);
    }

    private Optional<CsvRecord> lastEntryOf(List<CsvRecord> csvRecords) {
        if (csvRecords.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(csvRecords.get(csvRecords.size() - 1));
    }

    private boolean haveDifferentKeys(CsvRecord csvRecord1, CsvRecord csvRecord2) {
        return !Objects.equals(csvRecord1.getKey(), csvRecord2.getKey());
    }

    @Override
    public void close() {
        scanner.close();
    }

    @Override
    public boolean hasNext() {
        if (unresolvedRatesQueue.isEmpty()) {
            unresolvedRatesQueue.addAll(readNextBatchOfRates());
        }
        return !unresolvedRatesQueue.isEmpty();
    }

    @Override
    public UnresolvedRate next() {
        return unresolvedRatesQueue.poll();
    }
}
