package com.inttra.mercury.rates.batch.infrastructure;

import com.google.inject.ImplementedBy;
import com.inttra.mercury.rates.batch.infrastructure.logging.S3SpyWriter;
import com.inttra.mercury.rates.batch.infrastructure.logging.SpyReportMeta;

@ImplementedBy(S3SpyWriter.class)
public interface SpyWriter {
    SpyReportMeta writeData(Spy spy);
}
