package com.inttra.mercury.rates.batch.application.parsing.maersk;

import com.inttra.mercury.rates.batch.infrastructure.utils.PeekableScanner;
import org.apache.commons.lang3.StringUtils;

import java.io.Closeable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Queue;

public class CsvReader implements Closeable, Iterator<UnresolvedRate> {
    private final PeekableScanner scanner;
    private final CsvRecordFactory csvRecordFactory;
    private final CsvHeaderFactory csvHeaderFactory = new CsvHeaderFactory();
    private final Queue<UnresolvedRate> unresolvedRatesQueue = new LinkedList<>();
    private final CsvRecordToUnresolvedRateMapper mapper = new CsvRecordToUnresolvedRateMapper();

    public CsvReader(String csvSource) {
        Objects.requireNonNull(csvSource, "csvSource");

        this.scanner = new PeekableScanner(csvSource);
        CsvHeader csvHeader = parseHeader();
        this.csvRecordFactory = new CsvRecordFactory(csvHeader);
    }

    private CsvHeader parseHeader() {
        if (!scanner.hasNextLine()) {
            throw new RuntimeException("The csv file is empty");
        }
        String header = scanner.nextLine();
        return csvHeaderFactory.fromString(header);
    }

    private List<UnresolvedRate> readNextBatchOfRates() {
        List<CsvRecord> csvRecords = new ArrayList<>();

        while (scanner.hasNextLine()) {
            String record = scanner.peekLine();
            if (StringUtils.isBlank(record)) {
                scanner.nextLine();
                continue;
            }

            CsvRecord csvRecord = csvRecordFactory.fromString(record);

            if (!isPreviousCsvRecordKeyEqualTo(csvRecords, csvRecord)) {
                break;
            }

            csvRecords.add(csvRecord);
            scanner.nextLine();
        }

        return mapper.map(csvRecords);
    }

    private boolean isPreviousCsvRecordKeyEqualTo(List<CsvRecord> csvRecords, CsvRecord csvRecord) {
        if (csvRecords.isEmpty()) {
            return true;
        }
        CsvRecord lastCsvRecord = csvRecords.get(csvRecords.size() - 1);
        return Objects.equals(lastCsvRecord.getKey(), csvRecord.getKey());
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
