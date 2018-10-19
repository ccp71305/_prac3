package com.inttra.mercury.rates.batch.application.parsing.maersk;

import com.inttra.mercury.rates.batch.infrastructure.utils.PeekableScanner;
import com.inttra.mercury.rates.commons.domain.validation.Result;

import java.util.Objects;

public class CsvReaderFactory {
    public CsvReader createFrom(String content) {
        Objects.requireNonNull(content, "content");

        PeekableScanner scanner = new PeekableScanner(content);
        Result<CsvHeader> csvHeaderOrError = parseHeader(scanner);
        if (csvHeaderOrError.isFailure()) {
            throw new RuntimeException(csvHeaderOrError.getErrorString());
        }

        return new CsvReader(csvHeaderOrError.get(), scanner);
    }

    private Result<CsvHeader> parseHeader(PeekableScanner scanner) {
        if (!scanner.hasNextLine()) {
            return Result.failure("CSV file is empty");
        }
        String header = scanner.nextLine();
        return new CsvHeaderFactory().fromString(header);
    }
}
