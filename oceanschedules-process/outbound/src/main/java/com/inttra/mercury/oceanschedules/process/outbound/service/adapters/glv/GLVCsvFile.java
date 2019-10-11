package com.inttra.mercury.oceanschedules.process.outbound.service.adapters.glv;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import com.inttra.mercury.oceanschedules.process.outbound.model.DeltaPortPairSchedule;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Serializable;
import java.util.Iterator;

@Slf4j
public class GLVCsvFile implements Serializable {

    // Customized schema based on DeltaPortPairSchedule
    // NOTE: added inttraCompanyId, which is not a "real" property of DeltaPortPairSchedule
    private static final CsvSchema GLV_SCHEMA = CsvSchema.builder()
            .addColumn("interchangeTimestamp", CsvSchema.ColumnType.STRING)
            .addColumn("documentTimestamp", CsvSchema.ColumnType.STRING)
            .addColumn("actionType", CsvSchema.ColumnType.STRING)
            .addColumn("conveyanceReferenceNumber", CsvSchema.ColumnType.STRING)
            .addColumn("inttraCompanyId", CsvSchema.ColumnType.NUMBER_OR_STRING)
            .addColumn("vesselName", CsvSchema.ColumnType.STRING)
            .addColumn("lloydsNumber", CsvSchema.ColumnType.STRING)
            .addColumn("vesselOwner", CsvSchema.ColumnType.STRING)
            .addColumn("voyageNumber", CsvSchema.ColumnType.STRING)
            .addColumn("alternateVoyageNumber", CsvSchema.ColumnType.STRING)
            .addColumn("serviceName", CsvSchema.ColumnType.STRING)
            .addColumn("loadPortUnLocCode", CsvSchema.ColumnType.STRING)
            .addColumn("loadPortName", CsvSchema.ColumnType.STRING)
            .addColumn("loadPortLocationId", CsvSchema.ColumnType.NUMBER_OR_STRING)
            .addColumn("loadPortDepartureDate", CsvSchema.ColumnType.STRING)
            .addColumn("destinationPortUnLocCode", CsvSchema.ColumnType.STRING)
            .addColumn("destinationPortName", CsvSchema.ColumnType.STRING)
            .addColumn("destinationPortLocationId", CsvSchema.ColumnType.NUMBER_OR_STRING)
            .addColumn("destinationPortArrivalDate", CsvSchema.ColumnType.STRING)
            .build();

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(JsonGenerator.Feature.IGNORE_UNKNOWN, true);

    private static final ObjectWriter CSV_WRITER = new CsvMapper()
            .configure(JsonGenerator.Feature.IGNORE_UNKNOWN, true)
            .writer(GLV_SCHEMA);

    private final OutputStreamWriter outputStreamWriter;
    private final String csvFileName;
    private final String carrierInttraCompanyId;

    public GLVCsvFile(String csvFileName, String carrierInttraCompanyId) throws IOException {
        this.csvFileName = csvFileName;
        this.carrierInttraCompanyId = carrierInttraCompanyId;
        this.outputStreamWriter = createOutputStreamWriter(csvFileName);
        writeHeader(outputStreamWriter);
    }

    private OutputStreamWriter createOutputStreamWriter(String  csvFileName) throws IOException {
        File tempFile = new File(csvFileName);
        FileOutputStream tempFileOutputStream = new FileOutputStream(tempFile);
        BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(tempFileOutputStream);
        return new OutputStreamWriter(bufferedOutputStream);
    }

    private void writeHeader(OutputStreamWriter  outputStreamWriter) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (CsvSchema.Column column : GLV_SCHEMA) {
            sb.append(column.getName()).append(",");
        }
        sb.setLength(sb.length() -1);
        outputStreamWriter.write(sb.toString());
        outputStreamWriter.write(System.lineSeparator());
    }

    public String getCsvFileName() {
        return csvFileName;
    }

    public void close() throws IOException {
        outputStreamWriter.close();
    }

    /**
     * Write deltaPortPairSchedule in a CSV format to an output stream, using GLV_SCHEMA to identify selected properties
     * NOTE: inttraCompanyId is not a "real" property of DeltaPortPairSchedule
     * It is appended using Jackson annotation JSON_APPEND
     * This method WILL NOT close the output stream. It will just append a new line of data.
     *
     * @param deltaPortPairSchedule - Data to be written to CSV file
     * @throws Exception - Covers mapping or IO exceptions
     */
    public void write(DeltaPortPairSchedule deltaPortPairSchedule) throws Exception {
        log.info("Should be writing {}", deltaPortPairSchedule);
        outputStreamWriter.write(CSV_WRITER.withAttribute("inttraCompanyId", carrierInttraCompanyId).writeValueAsString(deltaPortPairSchedule));
    }

    /**
     * Write all data from iterator, in a CSV format to an output stream, using GLV_SCHEMA to identify selected properties
     * NOTE: inttraCompanyId is not a "real" property of DeltaPortPairSchedule
     * It is appended using Jackson annotation JSON_APPEND
     * This method WILL close the output stream.
     *
     * @param deltaPortPairScheduleIterator - Data to be written to CSV file
     * @throws Exception - Covers mapping or IO exceptions
     */
    public void write(Iterator<DeltaPortPairSchedule> deltaPortPairScheduleIterator) throws Exception {
        while (deltaPortPairScheduleIterator.hasNext()) {
            write(deltaPortPairScheduleIterator.next());
        }
        close();
    }
}
