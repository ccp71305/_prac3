package com.inttra.mercury.rates.batch.infrastructure.logging;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SpyReportMeta {
    String reportPath;
}
