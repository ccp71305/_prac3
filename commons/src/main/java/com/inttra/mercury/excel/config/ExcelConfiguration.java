package com.inttra.mercury.excel.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExcelConfiguration {

    @NotEmpty
    @Valid
    private String tempFileStorageLocation;

    private int deleteTempFileAfterIntervalInSeconds = 600;

    private int tempFileProcessorInvocationInMinutes = 60;
}
