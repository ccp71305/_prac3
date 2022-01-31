package com.inttra.mercury.selfservicereportsengine.engine.model;

import com.google.common.base.Strings;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import javax.validation.constraints.NotNull;
import java.io.ByteArrayInputStream;
import java.io.IOException;

@Slf4j
@AllArgsConstructor
@Builder
@Data
public class ReportFile {

    @NotNull
    private final String name;

    @NotNull
    private final String fileExtension;


    public String getFileExtension() {
        if(Strings.isNullOrEmpty(fileExtension)) {
            return null;
        }
        return fileExtension.toUpperCase();
    }

    private ByteArrayInputStream dataStream;

    public void dispose() throws IOException {
        if(dataStream != null) {
            dataStream.close();
        }
    }
}
