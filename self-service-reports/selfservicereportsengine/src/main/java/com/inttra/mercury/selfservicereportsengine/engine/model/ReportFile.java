package com.inttra.mercury.selfservicereportsengine.engine.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayInputStream;
import java.io.IOException;

@Slf4j
@AllArgsConstructor
@Builder
@Data
public class ReportFile {

    private final String name;
    private ByteArrayInputStream dataStream;

    public void dispose() throws IOException {
        if(dataStream != null) {
            dataStream.close();
        }
    }
}
