package com.inttra.mercury.rates.application.parsing.maersk;

import com.inttra.mercury.rates.infrastructure.FileStorage;
import com.inttra.mercury.rates.infrastructure.filestorage.FileStorageItem;
import com.inttra.mercury.rates.infrastructure.utils.PeekableScanner;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Queue;

public class CsvReader {
    private final PeekableScanner scanner;
    private final CsvRecordFactory csvRecordFactory;
    private final CsvHeaderFactory csvHeaderFactory = new CsvHeaderFactory();
    private final Queue<UnresolvedRate> unresolvedRatesQueue = new LinkedList<>();
    private final CsvRecordToUnresolvedRateMapper mapper = new CsvRecordToUnresolvedRateMapper();

    public CsvReader(FileStorage fileStorage, FileStorageItem fileStorageItem) {
        Objects.requireNonNull(fileStorage, "fileStorage");
        Objects.requireNonNull(fileStorageItem, "fileStorageItem");

        this.scanner = new PeekableScanner(
                readCsv(
                        fileStorage,
                        fileStorageItem));

        CsvHeader csvHeader = parseHeader();
        this.csvRecordFactory = new CsvRecordFactory(csvHeader);
    }

    private String readCsv(FileStorage fileStorage, FileStorageItem fileStorageItem) {
        return fileStorage.get(
                fileStorageItem.getBucket(),
                fileStorageItem.getPath());
    }

    private CsvHeader parseHeader() {
        if (!scanner.hasNextLine()) {
            throw new RuntimeException("The csv file is empty");
        }
        String header = scanner.nextLine();
        return csvHeaderFactory.fromString(header);
    }

    public UnresolvedRate readUnresolvedRate() {
        if (!unresolvedRatesQueue.isEmpty()) {
            return unresolvedRatesQueue.poll();
        }
        unresolvedRatesQueue.addAll(readNextBatchOfRates());
        return unresolvedRatesQueue.isEmpty() ? null : unresolvedRatesQueue.poll();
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
}
