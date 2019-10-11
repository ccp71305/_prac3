package com.inttra.mercury.oceanschedules.process.outbound.service.adapters.glv;

import com.inttra.mercury.oceanschedules.process.outbound.model.DeltaPortPairSchedule;
import com.opencsv.bean.HeaderColumnNameTranslateMappingStrategy;
import com.opencsv.bean.StatefulBeanToCsv;
import com.opencsv.bean.StatefulBeanToCsvBuilder;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public class GLVCsvFile {
    private final static Map<String,String> COLUM_HEADERS = new LinkedHashMap<String, String>() {{
        put( "interchangeTimestamp", "interchangeTimestamp" );
        put( "documentTimestamp", "documentTimestamp" );
        put( "actionType", "actionType" );
        put( "conveyanceReferenceNumber", "conveyanceReferenceNumber" );
        put( "inttraCompanyId", "carrierId" );
        put( "vesselName", "vesselName" );
        put( "lloydsNumber", "lloydsNumber" );
        put( "vesselOwner", "vesselOwner" );
        put( "voyageNumber", "voyageNumber" );
        put( "alternateVoyageNumber", "alternateVoyageNumber" );
        put( "serviceName", "serviceName" );
        put( "loadPortUnLocCode", "loadPortUnLocCode" );
        put( "loadPortName", "loadPortName" );
        put( "loadPortLocationId", "loadPortLocationId" );
        put( "loadPortDepartureDate", "loadPortDepartureDate" );
        put( "destinationPortUnLocCode", "destinationPortUnLocCode" );
        put( "destinationPortName", "destinationPortName" );
        put( "destinationPortLocationId", "destinationPortLocationId" );
        put( "destinationPortArrivalDate", "destinationPortArrivalDate" );
    }};

    private final BufferedWriter fileWriter;
    private final StatefulBeanToCsv<DeltaPortPairSchedule> csvWriter;
    private final String csvFileName;
    private final Integer carrierInttraCompanyId;

    public GLVCsvFile(String csvFileName, String carrierInttraCompanyId) throws IOException {
        this.csvFileName = csvFileName;
        this.fileWriter = new BufferedWriter(new FileWriter(csvFileName));
        this.carrierInttraCompanyId = Integer.valueOf(carrierInttraCompanyId);
        this.csvWriter =  createCsvWriter(fileWriter);
        writeHeader();
    }

    private StatefulBeanToCsv<DeltaPortPairSchedule> createCsvWriter(BufferedWriter fileWriter) {
        HeaderColumnNameTranslateMappingStrategy<DeltaPortPairSchedule> mappingStrategy = new HeaderColumnNameTranslateMappingStrategy<>();
        mappingStrategy.setType(DeltaPortPairSchedule.class);
        mappingStrategy.setColumnMapping(COLUM_HEADERS);
        StatefulBeanToCsvBuilder<DeltaPortPairSchedule> builder = new StatefulBeanToCsvBuilder<>(fileWriter);
        return builder.withMappingStrategy(mappingStrategy).build();
    }

    private void writeHeader() throws IOException {
        StringBuilder sb = new StringBuilder();
        COLUM_HEADERS.keySet().forEach(header -> sb.append(header).append(","));
        sb.setLength(sb.length()-1);
        fileWriter.write(sb.toString());
        fileWriter.newLine();
    }

    public String getCsvFileName() {
        return csvFileName;
    }

    public void close() throws IOException {
        fileWriter.close();
    }

    public void write(DeltaPortPairSchedule deltaPortPairSchedule) throws Exception {
        deltaPortPairSchedule.setCarrierId(carrierInttraCompanyId);
        csvWriter.write(deltaPortPairSchedule);
    }

}
