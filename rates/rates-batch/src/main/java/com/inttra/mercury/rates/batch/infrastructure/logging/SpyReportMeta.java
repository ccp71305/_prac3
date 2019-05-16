package com.inttra.mercury.rates.batch.infrastructure.logging;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SpyReportMeta {
    String reportPath;
}
