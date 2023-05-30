package com.inttra.mercury.manage.geography.services;

import com.amazonaws.services.s3.AmazonS3;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.excel.ExcelReader;
import com.inttra.mercury.excel.impl.ExcelWriter;
import com.inttra.mercury.excel.impl.ResultSheet;
import com.inttra.mercury.manage.geography.model.CountryDetail;
import com.inttra.mercury.manage.geography.model.GeographyActionType;
import com.inttra.mercury.manage.geography.model.GeographyIdentifier;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.GeographyType;
import com.inttra.mercury.manage.geography.model.LocationDetail;
import com.inttra.mercury.manage.geography.model.SubdivisionDetail;
import com.inttra.mercury.manage.geography.persistence.GeographyManagementDao;
import com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailDao;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.FileNameUtils;
import org.apache.commons.io.FileUtils;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.util.TempFile;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;

import javax.inject.Named;
import javax.ws.rs.core.StreamingOutput;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.inttra.mercury.manage.geography.model.Constants.ALLOWED_UPLOAD_FILE_EXTENSION;
import static com.inttra.mercury.manage.geography.model.Constants.BATCH_SIZE_FOR_EXPORTS;
import static com.inttra.mercury.manage.geography.model.Constants.COUNTRY_SHEET_COLUMN;
import static com.inttra.mercury.manage.geography.model.Constants.COUNTRY_SHEET_NAME;
import static com.inttra.mercury.manage.geography.model.Constants.GEO_MANAGEMENT_FILE_STORAGE;
import static com.inttra.mercury.manage.geography.model.Constants.LOCATION_SHEET_COLUMN;
import static com.inttra.mercury.manage.geography.model.Constants.LOCATION_SHEET_NAME;
import static com.inttra.mercury.manage.geography.model.Constants.MAX_ITERATIONS_FOR_EXPORTS;
import static com.inttra.mercury.manage.geography.model.Constants.MAX_UPLOAD_FILE_SIZE;
import static com.inttra.mercury.manage.geography.model.Constants.ROW_OFFSET;
import static com.inttra.mercury.manage.geography.model.Constants.SUBDIVISION_SHEET_COLUMN;
import static com.inttra.mercury.manage.geography.model.Constants.SUBDIVISION_SHEET_NAME;
import static com.inttra.mercury.manage.geography.model.Constants.TOTAL_SHEET;


@Slf4j
public class GeographyManagementService {

    private final GeographyManagementDao geographyManagementDao;
    private final GeographyStagingDetailDao geographyStagingDetailDao;
    private final AmazonS3 amazonS3;
    private final String geo_Management_s3_bucketName;

    @Inject
    public GeographyManagementService(GeographyManagementDao geographyManagementDao,
                                      GeographyStagingDetailDao geographyStagingDetailDao,
                                      AmazonS3 amazonS3,
                                      @Named(GEO_MANAGEMENT_FILE_STORAGE) String geo_Management_s3_bucketName) {
        this.geographyManagementDao = geographyManagementDao;
        this.geographyStagingDetailDao = geographyStagingDetailDao;
        this.amazonS3 = amazonS3;
        this.geo_Management_s3_bucketName = geo_Management_s3_bucketName;
    }

    public StreamingOutput getGeographyDataToExport() {

        //create excel writer
        ExcelWriter excelWriter = new ExcelWriter();

        //write country data to Excel sheet
        excelWriter.writeToSheet(ResultSheet.builder()
                                         .name(COUNTRY_SHEET_NAME)
                                         .rowsOffSet(ROW_OFFSET)
                                         .results(Arrays.asList(getCountryData().toArray()))
                                         .headerClass(CountryDetail.class)
                                         .addHeaders(true)
                                         .build());

        //write sub-division data to Excel sheet
        excelWriter.writeToSheet(ResultSheet.builder()
                                         .name(SUBDIVISION_SHEET_NAME)
                                         .rowsOffSet(ROW_OFFSET)
                                         .results(Arrays.asList(getSubdivisionData().toArray()))
                                         .headerClass(SubdivisionDetail.class)
                                         .addHeaders(true)
                                         .build());

        //write location data to Excel sheet
        //due to location data is more than 110k we are writing in chunks
        int counter = 0;        //counter for not iterate more than limit and avoid infinite iteration
        int offset = 0;         //location offset for fetch data from db
        int rowsOffSet = 1;     //location execl sheet row offset

        while (counter <= MAX_ITERATIONS_FOR_EXPORTS) {
            counter++;
            List<LocationDetail> locationData = getLocationData(offset);
            if (!locationData.isEmpty()) {
                excelWriter.writeToSheet(ResultSheet.builder()
                                                 .name(LOCATION_SHEET_NAME)
                                                 .rowsOffSet(rowsOffSet)
                                                 .results(Arrays.asList(locationData.toArray()))
                                                 .headerClass(LocationDetail.class)
                                                 .addHeaders((offset == 0))
                                                 .build());
                offset = offset + locationData.size();
                rowsOffSet = rowsOffSet + locationData.size();
            } else {
                break;
            }
        }

        StreamingOutput streamingOutput = excelWriter.getWorkBookAsStreaming();

        //dispose excel writer
        /*try {
            excelWriter.close();
        } catch (Exception e) {
            log.error("Error while closing Excel writer: ", e);
        }*/

        return streamingOutput;
    }

    public void uploadGeographyData(InttraPrincipal loggedInUser, InputStream fileInputStream, FormDataContentDisposition fileDetail, long fileSizeInBytes) throws IOException {
        validateFile(fileDetail, fileSizeInBytes);
        File tempImportFile =  TempFile.createTempFile(UUID.randomUUID().toString(), ".xlsx");
        FileUtils.copyInputStreamToFile(fileInputStream, tempImportFile);

        ExcelReader reader = null;
        try {
            reader = new ExcelReader(tempImportFile, 5000);
            validateFileContent(reader);
            String filePath = uploadFileInAmazonS3(tempImportFile, fileDetail.getFileName());
            readAndSaveData(reader, filePath);
        } catch (InvalidFormatException e) {
            log.error("Error while creating or reading by excel reader");
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (Exception e) {
                    log.error("Error while closing excel reader");
                }
            }
        }
    }

    private void readAndSaveData(ExcelReader reader, String filePath) {
        readAndSaveCountryData(reader, filePath);
        readAndSaveSubDivisionData(reader, filePath);
        readAndSaveLocationData(reader, filePath);
    }

    private void validateFileContent(ExcelReader reader) {
        if (TOTAL_SHEET != reader.getNumberOfSheets()) {
            throw new IllegalArgumentException("File not having required number of sheets.");
        }

        if (reader.validateSheetNames(Arrays.asList(COUNTRY_SHEET_NAME, SUBDIVISION_SHEET_NAME, LOCATION_SHEET_NAME))) {
            throw new IllegalArgumentException("File having incorrect sheet names.");
        }

        if (reader.validateSheetsColumns(Arrays.asList(COUNTRY_SHEET_COLUMN, SUBDIVISION_SHEET_COLUMN, LOCATION_SHEET_COLUMN))) {
            throw new IllegalArgumentException("File having incorrect sheet columns.");
        }
    }

    private void readAndSaveCountryData(ExcelReader reader, String filePath) {
        int rowOffSet = 1;
        while (!reader.getEndOfSheet(reader.getSheetIndex(COUNTRY_SHEET_NAME))) {
            ResultSheet resultSheet = ResultSheet.builder()
                                        .name(COUNTRY_SHEET_NAME)
                                        .rowsOffSet(rowOffSet)
                                        .results(new ArrayList<>())
                                        .headerClass(CountryDetail.class)
                                        .addHeaders(true)
                                        .build();

            resultSheet = reader.readFromSheet(resultSheet);
            saveCountryData(resultSheet.getResults(), filePath);
            rowOffSet = rowOffSet + resultSheet.getResults().size();
        }
    }


    private void readAndSaveSubDivisionData(ExcelReader reader, String filePath) {
        int rowOffSet = 1;
        while (!reader.getEndOfSheet(reader.getSheetIndex(SUBDIVISION_SHEET_NAME))) {
            ResultSheet resultSheet = ResultSheet.builder()
                    .name(SUBDIVISION_SHEET_NAME)
                    .rowsOffSet(rowOffSet)
                    .results(new ArrayList<>())
                    .headerClass(SubdivisionDetail.class)
                    .addHeaders(true)
                    .build();

            resultSheet = reader.readFromSheet(resultSheet);
            saveSubDivisionData(resultSheet.getResults(), filePath);
            rowOffSet = rowOffSet + resultSheet.getResults().size();
        }
    }

    private void readAndSaveLocationData(ExcelReader reader, String filePath) {
        int rowOffSet = 1;
        while (!reader.getEndOfSheet(reader.getSheetIndex(LOCATION_SHEET_NAME))) {
            ResultSheet resultSheet = ResultSheet.builder()
                    .name(LOCATION_SHEET_NAME)
                    .rowsOffSet(rowOffSet)
                    .results(new ArrayList<>())
                    .headerClass(LocationDetail.class)
                    .addHeaders(true)
                    .build();

            resultSheet = reader.readFromSheet(resultSheet);
            saveLocationData(resultSheet.getResults(), filePath);
            rowOffSet = rowOffSet + resultSheet.getResults().size();
        }
    }

    private void saveCountryData(List<Object> results, String filePath) {
        List<CountryDetail> countryDetailList = results.stream()
                .map(obj -> (CountryDetail) obj)
                .filter(countryDetail -> !countryDetail.getAction().equals(GeographyActionType.EXPORT))
                .collect(Collectors.toList());

        countryDetailList.forEach(countryDetail -> {
            List<GeographyIdentifier> identifiers = getIdentifiers(countryDetail.getIdentifiers());
            GeographyStagingDetail geographyStagingDetail = GeographyStagingDetail.builder()
                                                   .countryId(countryDetail.getId())
                                                   .standardName(countryDetail.getStandardName())
                                                   .status(GeographyImportStatus.STAGED)
                                                   .identifiers(identifiers)
                                                   .type(GeographyType.Country)
                                                   .createdDate(countryDetail.getCreatedDate().toInstant().atOffset(ZoneOffset.UTC))
                                                   .createdBy(countryDetail.getCreatedBy())
                                                   .lastModifiedDate(countryDetail.getLastModifiedDate().toInstant().atOffset(ZoneOffset.UTC))
                                                   .lastModifiedBy(countryDetail.getLastModifiedBy())
                                                   .action(countryDetail.getAction())
                                                   .importFileLocation(filePath)
                                                   .build();
            validateGeographyStagingDetail(geographyStagingDetail);
            geographyStagingDetailDao.save(geographyStagingDetail);
        });

    }

    private void saveSubDivisionData(List<Object> results, String filePath) {
        List<SubdivisionDetail> subdivisionDetailList = results.stream()
                .map(obj -> (SubdivisionDetail) obj)
                .filter(subdivisionDetail -> !subdivisionDetail.getAction().equals(GeographyActionType.EXPORT))
                .collect(Collectors.toList());

        subdivisionDetailList.forEach(subdivisionDetail -> {
            List<GeographyIdentifier> identifiers = getIdentifiers(subdivisionDetail.getIdentifiers());
            GeographyStagingDetail geographyStagingDetail = GeographyStagingDetail.builder()
                                                   .subdivisionId(subdivisionDetail.getId())
                                                   .countryId(subdivisionDetail.getCountryReferenceId())
                                                   .standardName(subdivisionDetail.getStandardName())
                                                   .status(GeographyImportStatus.STAGED)
                                                   .identifiers(identifiers)
                                                   .createdDate(subdivisionDetail.getCreatedDate().toInstant().atOffset(ZoneOffset.UTC))
                                                   .createdBy(subdivisionDetail.getCreatedBy())
                                                   .lastModifiedDate(subdivisionDetail.getLastModifiedDate().toInstant().atOffset(ZoneOffset.UTC))
                                                   .lastModifiedBy(subdivisionDetail.getLastModifiedBy())
                                                   .action(subdivisionDetail.getAction())
                                                   .importFileLocation(filePath)
                                                   .build();
            validateGeographyStagingDetail(geographyStagingDetail);
            geographyStagingDetailDao.save(geographyStagingDetail);
        });
    }

    private void saveLocationData(List<Object> results, String filePath) {
        List<LocationDetail> locationDetailList = results.stream()
                .map(obj -> (LocationDetail) obj)
                .filter(locationDetail -> !locationDetail.getAction().equals(GeographyActionType.EXPORT))
                .collect(Collectors.toList());

        locationDetailList.forEach(locationDetail -> {
            List<GeographyIdentifier> identifiers = getIdentifiers(locationDetail.getIdentifiers());
            GeographyStagingDetail geographyStagingDetail = GeographyStagingDetail.builder()
                                                   .locationId(locationDetail.getLocationId())
                                                   .subdivisionId(locationDetail.getSubdivisionReferenceId())
                                                   .countryId(locationDetail.getCountryReferenceId())
                                                   .standardName(locationDetail.getStandardName())
                                                   .status(GeographyImportStatus.STAGED)
                                                   .identifiers(identifiers)
                                                   .createdDate(locationDetail.getCreatedDate().toInstant().atOffset(ZoneOffset.UTC))
                                                   .createdBy(locationDetail.getCreatedBy())
                                                   .lastModifiedDate(locationDetail.getLastModifiedDate().toInstant().atOffset(ZoneOffset.UTC))
                                                   .lastModifiedBy(locationDetail.getLastModifiedBy())
                                                   .action(locationDetail.getAction())
                                                   .importFileLocation(filePath)
                                                   .build();
            validateGeographyStagingDetail(geographyStagingDetail);
            geographyStagingDetailDao.save(geographyStagingDetail);
        });
    }

    private void validateGeographyStagingDetail(GeographyStagingDetail detail) {
        //(countryDetail.getId() == 0 || identifiers.isEmpty()) ? GeographyImportStatus.FAILED : GeographyImportStatus.STAGED
        //(subdivisionDetail.getId() == 0 || identifiers.isEmpty()) ? GeographyImportStatus.FAILED : GeographyImportStatus.STAGED
        //(locationDetail.getLocationId() == 0 || identifiers.isEmpty()) ? GeographyImportStatus.FAILED : GeographyImportStatus.STAGED
        //check duplicate record
        //if duplicate mark status as duplicate data
    }

    private List<GeographyIdentifier> getIdentifiers(String value) {
        List<GeographyIdentifier> results = new ArrayList<>();
        String[] identifiers = value.split("\\|");
        for (String identifier: identifiers) {
            String[] typeAndValue = identifier.split("-");
            results.add(GeographyIdentifier.builder().type(typeAndValue[0]).value(typeAndValue[1]).build());
        }
        return results;
    }

    private String uploadFileInAmazonS3(File fileToUpload, String fileName) {
        String fileNameAppender = LocalDateTime.now().format(DateTimeFormatter.ofPattern("YYYYMMDDHHMM"));
        String yearDir = LocalDateTime.now().format(DateTimeFormatter.ofPattern("YYYY"));
        String filePath = "importfiles/" + yearDir + "/" + fileName.substring(0, fileName.lastIndexOf('.')) + "-" + fileNameAppender + ".xlsx";
        amazonS3.putObject(geo_Management_s3_bucketName, filePath, fileToUpload);
        return "s3://" + geo_Management_s3_bucketName + "/" + filePath;
    }

    private void validateFile(FormDataContentDisposition fileDetail, long fileSizeInBytes) {
        if (fileSizeInBytes > MAX_UPLOAD_FILE_SIZE) {
            throw new IllegalArgumentException("File size exceeds the allowed limit");
        }

        if (!ALLOWED_UPLOAD_FILE_EXTENSION.equalsIgnoreCase(FileNameUtils.getExtension(fileDetail.getFileName()))) {
            throw new IllegalArgumentException("Invalid file extension. Only " + ALLOWED_UPLOAD_FILE_EXTENSION + " files are allowed");
        }
    }
  
    private List<CountryDetail> getCountryData() {
        return geographyManagementDao.getAllCountry()
                .stream()
                .map(countryDetail -> {
                    countryDetail.setAction(GeographyActionType.EXPORT);
                    return countryDetail;
                }).collect(Collectors.toList());
    }

    private List<SubdivisionDetail> getSubdivisionData() {
        return geographyManagementDao.getAllSubDivision()
                .stream()
                .map(subdivisionDetail -> {
                    subdivisionDetail.setAction(GeographyActionType.EXPORT);
                    return subdivisionDetail;
                }).collect(Collectors.toList());
    }

    private List<LocationDetail> getLocationData(int offset) {
        return geographyManagementDao.getBatchedLocations(BATCH_SIZE_FOR_EXPORTS, offset)
                .stream()
                .map(locationDetail -> {
                    locationDetail.setAction(GeographyActionType.EXPORT);
                    return locationDetail;
                }).collect(Collectors.toList());
    }
}
