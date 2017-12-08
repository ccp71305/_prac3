package com.inttra.mercury.cam.contract.csv;

import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.csv.model.ContractCsvRecord;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Slf4j
@Singleton
public class ContractCsvReader {
    private final static char PIPE_DELIMETER = '|';

    private final CSVFormat csvFormat = CSVFormat.DEFAULT
            .withFirstRecordAsHeader()
            .withHeader(ContractCsvRecord.HEADER)
            .withDelimiter(PIPE_DELIMETER)
            .withTrim();

    public List<ContractCsvRecord> read(InputStream fileInputStream) {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(fileInputStream))) {
            Iterable<CSVRecord> csvRecords = csvFormat.parse(br);
            return StreamSupport.stream(csvRecords.spliterator(), false)
                    .map(ContractCsvRecord::new)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Unable to read uploaded file to import contracts");
            throw new CannotParseContractsCsvFileException(e);
        }
    }

    static class CannotParseContractsCsvFileException extends RuntimeException {
        CannotParseContractsCsvFileException(Exception e) {
            super(e);
        }
    }
}
