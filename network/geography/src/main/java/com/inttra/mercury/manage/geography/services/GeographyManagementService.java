package com.inttra.mercury.manage.geography.services;

import com.amazonaws.services.s3.AmazonS3;
import com.google.common.base.Strings;
import com.google.common.collect.Iterables;
import com.google.common.io.Files;
import com.google.inject.Inject;
import com.inttra.mercury.excel.impl.Cell;
import com.inttra.mercury.excel.impl.Column;
import com.inttra.mercury.excel.impl.ExcelReader;
import com.inttra.mercury.excel.impl.ExcelRow;
import com.inttra.mercury.excel.impl.ExcelWriter;
import com.inttra.mercury.excel.impl.ResultSheet;
import com.inttra.mercury.manage.geography.model.ComparedGeographyDetail;
import com.inttra.mercury.manage.geography.model.Constants;
import com.inttra.mercury.manage.geography.model.CountryDetail;
import com.inttra.mercury.manage.geography.model.FunctionCode;
import com.inttra.mercury.manage.geography.model.GeographyActionType;
import com.inttra.mercury.manage.geography.model.GeographyIdentifier;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetails;
import com.inttra.mercury.manage.geography.model.GeographyType;
import com.inttra.mercury.manage.geography.model.ImportedFileDetails;
import com.inttra.mercury.manage.geography.model.LocationDetail;
import com.inttra.mercury.manage.geography.model.SubdivisionDetail;
import com.inttra.mercury.manage.geography.persistence.GeographyManagementDao;
import com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailDao;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.FileNameUtils;
import org.apache.commons.io.FileUtils;
import org.apache.poi.util.TempFile;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;

import javax.inject.Named;
import javax.ws.rs.ProcessingException;
import javax.ws.rs.core.StreamingOutput;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static com.inttra.mercury.excel.impl.Constants.DEFAULT_DATE_FORMATTER;
import static com.inttra.mercury.manage.geography.model.Constants.ALLOWED_UPLOAD_FILE_EXTENSION;
import static com.inttra.mercury.manage.geography.model.Constants.BATCH_SIZE_FOR_EXPORTS;
import static com.inttra.mercury.manage.geography.model.Constants.COUNTRY_SHEET_NAME;
import static com.inttra.mercury.manage.geography.model.Constants.GEO_MANAGEMENT_FILE_STORAGE;
import static com.inttra.mercury.manage.geography.model.Constants.LOCATION_SHEET_NAME;
import static com.inttra.mercury.manage.geography.model.Constants.MAX_ITERATIONS_FOR_EXPORTS;
import static com.inttra.mercury.manage.geography.model.Constants.MAX_UPLOAD_FILE_SIZE;
import static com.inttra.mercury.manage.geography.model.Constants.ROW_OFFSET;
import static com.inttra.mercury.manage.geography.model.Constants.SUBDIVISION_SHEET_NAME;


@Slf4j
public class GeographyManagementService {

    private final ComparedGeographyDetailService comparedGeographyDetailService;
    private final ImportValidationService importValidationService;
    private final GeographyManagementDao geographyManagementDao;
    private final GeographyStagingDetailDao geographyStagingDetailDao;
    private final AmazonS3 amazonS3;
    private final String geo_Management_s3_bucketName;

    @Inject
    public GeographyManagementService(ComparedGeographyDetailService comparedGeographyDetailService,
                                      GeographyManagementDao geographyManagementDao,
                                      GeographyStagingDetailDao geographyStagingDetailDao,
                                      AmazonS3 amazonS3,
                                      ImportValidationService importValidationService,
                                      @Named(GEO_MANAGEMENT_FILE_STORAGE) String geo_Management_s3_bucketName) {
        this.comparedGeographyDetailService = comparedGeographyDetailService;
        this.importValidationService = importValidationService;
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


    public void uploadGeographyData(InputStream fileInputStream, FormDataContentDisposition fileDetail, long fileSizeInBytes) throws Exception {
        try {
            // Validate basic conditions
            validateFile(fileDetail, fileSizeInBytes);

            // create a temp file (will be purged after defined interval)
            File importFile = TempFile.createTempFile(UUID.randomUUID().toString(), ".xlsx");
            FileUtils.copyInputStreamToFile(fileInputStream, importFile);

            // Upload file to s3
            ImportedFileDetails importedFileDetails = uploadFileInAmazonS3(importFile, fileDetail.getFileName());

            // process imports and store the results in STAGED
            processImports(importedFileDetails, importFile);

            // initiate record validations
            initiateImportValidations();

        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            throw ex;
        }
    }

    public void initiateImportValidations() {
        importValidationService.initiateValidation();
    }

    private void processImports(ImportedFileDetails importedFileDetails, File importFile) {
        try(ExcelReader reader = ExcelReader.getNewInstance(importFile)) {
            for (GeographyType geographyType : Arrays.asList(GeographyType.Country, GeographyType.Subdivision, GeographyType.Location)) {
                reader.processSheet(geographyType.getExcelSheetName(), getExcelRowConsumer(importedFileDetails, geographyType));
            }
        }
        catch (Exception ex) {
            log.error("Error during file import", ex);
            throw new ProcessingException(ex);
        }
    }

    private Consumer<ExcelRow> getExcelRowConsumer(ImportedFileDetails importedFileDetails, GeographyType geographyType) {
        return (row) -> {
            // Row number 0 is Header row.
            if(row.getRowNumber() > 0) {
                GeographyStagingDetail geographyStagingDetail = getGeographyStagingDetail(row, geographyType);
                geographyStagingDetail.setImportStatus(GeographyImportStatus.STAGED);
                geographyStagingDetail.setFileName(importedFileDetails.getFileName());
                geographyStagingDetail.setImportFileLocation(importedFileDetails.getS3FileLocation());

                if(!GeographyActionType.EXPORT.equals(geographyStagingDetail.getGeographyActionType())) {
                    geographyStagingDetailDao.insertGeographyStagingDetail(geographyStagingDetail);
                }
            }
        };
    }

    private Cell getCell(List<Cell> cells, int index) {
        return Iterables.tryFind(cells, cell -> (Character.getNumericValue(cell.getCellReference().charAt(0)) - 10) == index).or(new Cell(null, null));
    }

    private GeographyStagingDetail getGeographyStagingDetail(ExcelRow row, GeographyType geographyType) {
        GeographyStagingDetail geographyStagingDetail = GeographyStagingDetail.builder()
                                                            .importStatus(GeographyImportStatus.STAGED)
                                                            .geographyType(geographyType)
                                                            .build();

        for (Field field : geographyType.getMappingHeaderClass().getDeclaredFields()) {
            int index = field.getAnnotation(Column.class).index();
            String value = getCell(row.getCells(), index).getValue();
            switch (field.getName()) {
                case "countryId" :
                case "countryReferenceId" :
                    geographyStagingDetail.setCountryId(value != null ? Integer.parseInt(value) : 0);
                    break;
                case "subdivisionId" :
                case "subdivisionReferenceId" :
                    geographyStagingDetail.setSubdivisionId(value != null ? Integer.parseInt(value) : 0);
                    break;
                case "locationId" :
                    geographyStagingDetail.setLocationId(value != null ? Integer.parseInt(value) : 0);
                    break;
                case "standardName" :
                    geographyStagingDetail.setStandardName(value);
                    break;
                case "createdDate" :
                    geographyStagingDetail.setCreatedDate(convertStringToDate(value));
                    break;
                case "createdBy" :
                    geographyStagingDetail.setCreatedBy(value);
                    break;
                case "lastModifiedDate" :
                    geographyStagingDetail.setLastModifiedDate(convertStringToDate(value));
                    break;
                case "lastModifiedBy" :
                    geographyStagingDetail.setLastModifiedBy(value);
                    break;
                case "identifiers" :
                    geographyStagingDetail.setIdentifiers(getIdentifiers(value));
                    break;
                case "functionCodes" :
                    geographyStagingDetail.setFunctionCodes(getFunctionCodes(value));
                    break;
                case "alternateNames" :
                    geographyStagingDetail.setAlternateNames(Strings.isNullOrEmpty(value) ? Collections.emptyList() : Arrays.stream(value.split("\\|")).collect(Collectors.toList()));
                    break;
                case "action" :
                    geographyStagingDetail.setGeographyActionType(GeographyActionType.fromAttribute(value));
                    break;
            }
        }

        return geographyStagingDetail;
    }

    private static Date convertStringToDate(String value) {
        try {
            return Date.from(DEFAULT_DATE_FORMATTER.parse(value).toInstant());
        } catch (ParseException e) {
            return null;
        }
    }


    private void validateFile(FormDataContentDisposition fileDetail, long fileSizeInBytes) {
        if (fileSizeInBytes > MAX_UPLOAD_FILE_SIZE) {
            throw new IllegalArgumentException("File size exceeds the allowed limit");
        }

        if (!ALLOWED_UPLOAD_FILE_EXTENSION.equalsIgnoreCase(FileNameUtils.getExtension(fileDetail.getFileName()))) {
            throw new IllegalArgumentException("Invalid file extension. Only " + ALLOWED_UPLOAD_FILE_EXTENSION + " files are allowed");
        }
    }


    private ImportedFileDetails uploadFileInAmazonS3(File fileToUpload, String fileName) {
        try {

            String s3FileName = String.format("%s-%s.xlsx", Files.getNameWithoutExtension(fileName),
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("YYYYMMDDHHMM")));
            String filePath = String.format("%s/%s/%s", Constants.S3_BUCKET_FOLDER ,
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("YYYY")),
                    s3FileName);
            amazonS3.putObject(geo_Management_s3_bucketName, filePath, fileToUpload);
            return ImportedFileDetails.builder().fileName(s3FileName).s3FileLocation(filePath).build();
        }
        catch (Exception ex) {
            log.error("Error while uploading file : " + fileName, ex);
            throw ex;
        }
    }

    private List<GeographyIdentifier> getIdentifiers(String value) {
        List<GeographyIdentifier> results = new ArrayList<>();
        String[] identifiers = value.split("\\|");
        for (String identifier: identifiers) {
            String[] typeAndValue = identifier.split("-");
            if(typeAndValue.length == 2) {
                results.add(GeographyIdentifier.builder().type(typeAndValue[0]).value(typeAndValue[1]).build());
            } else if (typeAndValue.length == 1) {
                results.add(GeographyIdentifier.builder().type(typeAndValue[0]).build());
            }
        }
        return results;
    }

    private List<FunctionCode> getFunctionCodes(String value) {
        List<FunctionCode> results = new ArrayList<>();
        String[] functionCodes = value.split("\\|");
        for (String functionCode: functionCodes) {
            results.add(FunctionCode.fromFunctionCode(functionCode));
        }
        return results;
    }


    public GeographyStagingDetails getGeographyData(GeographyType geographyType, String fileName, GeographyImportStatus importStatus, int batchSize, int offset) {
        GeographyStagingDetails details = geographyStagingDetailDao.getGeographyStagingDetails(geographyType, fileName, importStatus, batchSize, offset);
        return details;
    }

    public ComparedGeographyDetail getComparedGeographyData(int id) throws IOException {

        Optional<GeographyStagingDetail> stagingDetail = geographyStagingDetailDao.getGeographyStagingDetail(id);
        if (stagingDetail.isPresent() && stagingDetail.get().getImportStatus().equals(GeographyImportStatus.PENDING_APPROVAL)) {
            return comparedGeographyDetailService.getComparedGeographyDetail(stagingDetail.get());
        }
        throw new IllegalArgumentException("Invalid Geography Staging Detail");
    }
}
