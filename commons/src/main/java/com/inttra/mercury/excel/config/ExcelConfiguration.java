package com.inttra.mercury.excel.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Positive;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExcelConfiguration {

    @NotEmpty
    @Valid
    private String tempFileStorageLocation;

    @Positive
    private int deleteTempFileAfterIntervalInSeconds = 600;

    @Positive
    private int tempFileProcessorInvocationInMinutes = 60;
}
