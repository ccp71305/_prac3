package com.inttra.mercury.manage.geography.services;

import com.amazonaws.services.s3.AmazonS3;
import com.google.common.collect.Iterables;
import com.google.inject.Inject;
import com.inttra.mercury.excel.impl.Cell;
import com.inttra.mercury.excel.impl.Column;
import com.inttra.mercury.excel.impl.ExcelReader;
import com.inttra.mercury.excel.impl.ExcelRow;
import com.inttra.mercury.excel.impl.ExcelWriter;
import com.inttra.mercury.excel.impl.ResultSheet;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import com.inttra.mercury.manage.geography.model.Constants;
import com.inttra.mercury.manage.geography.model.CountryDetail;
import com.inttra.mercury.manage.geography.model.FunctionCode;
import com.inttra.mercury.manage.geography.model.GeographyActionType;
import com.inttra.mercury.manage.geography.model.GeographyIdentifier;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetails;
import com.inttra.mercury.manage.geography.model.GeographyType;
import com.inttra.mercury.manage.geography.model.LocationDetail;
import com.inttra.mercury.manage.geography.model.SubdivisionDetail;
import com.inttra.mercury.manage.geography.persistence.GeographyManagementDao;
import com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailDao;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.FileNameUtils;
import org.apache.commons.io.FileUtils;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.openxml4j.exceptions.NotOfficeXmlFileException;
import org.apache.poi.openxml4j.exceptions.OpenXML4JException;
import org.apache.poi.util.TempFile;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.xml.sax.SAXException;

import javax.inject.Named;
import javax.ws.rs.core.StreamingOutput;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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


    private final CountryValidator countryValidator;
    private final SubdivisionValidator subdivisionValidator;
    private final LocationValidator locationValidator;
    private final GeographyManagementDao geographyManagementDao;
    private final GeographyStagingDetailDao geographyStagingDetailDao;
    private final AmazonS3 amazonS3;
    private final String geo_Management_s3_bucketName;
    private boolean isHeaderRow;

    @Inject
    public GeographyManagementService(CountryValidator countryValidator,
                                      SubdivisionValidator subdivisionValidator,
                                      LocationValidator locationValidator,
                                      GeographyManagementDao geographyManagementDao,
                                      GeographyStagingDetailDao geographyStagingDetailDao,
                                      AmazonS3 amazonS3,
                                      @Named(GEO_MANAGEMENT_FILE_STORAGE) String geo_Management_s3_bucketName) {
        this.countryValidator = countryValidator;
        this.subdivisionValidator = subdivisionValidator;
        this.locationValidator = locationValidator;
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


    public String uploadGeographyData(InputStream fileInputStream, FormDataContentDisposition fileDetail, long fileSizeInBytes) {
        validateFile(fileDetail, fileSizeInBytes);

        try {
            File tempImportFile = TempFile.createTempFile(UUID.randomUUID().toString(), ".xlsx");
            FileUtils.copyInputStreamToFile(fileInputStream, tempImportFile);
            String s3FileName = uploadFileInAmazonS3(tempImportFile, fileDetail.getFileName());

            ExcelReader reader = ExcelReader.getNewInstance(tempImportFile);
            processData(reader, CountryDetail.class, COUNTRY_SHEET_NAME, s3FileName, GeographyType.Country);
            processData(reader, SubdivisionDetail.class, SUBDIVISION_SHEET_NAME, s3FileName, GeographyType.Subdivision);
            processData(reader, LocationDetail.class, LOCATION_SHEET_NAME, s3FileName, GeographyType.Location);
            reader.close();
        } catch (InvalidFormatException | NotOfficeXmlFileException e) {
            log.error(e.getMessage());
            e.printStackTrace();
            return Constants.FILE_UPLOAD_FAILED_INVALID_FORMAT;
        } catch (Exception e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }
        return Constants.FILE_UPLOAD_SUCCESS;
    }

    private void processData(ExcelReader reader, Class headerClass, String sheetName, String s3FileName, GeographyType geographyType) throws IOException, InvalidFormatException, SAXException {
        this.isHeaderRow = true;
        Consumer<ExcelRow> countryConsumer = (row) -> {

            if (this.isHeaderRow) {
                //validateColumnStructure(headerClass);
                this.isHeaderRow = false;
                return;
            }

            GeographyStagingDetail geographyStagingDetail = this.getGeographyStagingDetail(headerClass, row.getCells(), s3FileName, geographyType);

            if (validateGeographyStagingDetail(geographyStagingDetail)) {
                geographyStagingDetailDao.save(geographyStagingDetail);
            }
        };
        reader.processSheet(sheetName, countryConsumer);
    }

    private Cell getCell(List<Cell> cells, int index) {
        return Iterables.tryFind(cells, cell -> (Character.getNumericValue(cell.getCellReference().charAt(0)) - 10) == index).or(new Cell(null, null));
    }

    private GeographyStagingDetail getGeographyStagingDetail(Class headerClass, List<Cell> cells, String s3FileName,
                                                             GeographyType geographyType) {
        GeographyStagingDetail geographyStagingDetail = GeographyStagingDetail.builder()
                                                            .importStatus(GeographyImportStatus.STAGED)
                                                            .fileName(s3FileName)
                                                            .importFileLocation(getS3FileLink(s3FileName))
                                                            .geographyType(geographyType)
                                                            .build();

        for (Field field : headerClass.getDeclaredFields()) {
            int index = field.getAnnotation(Column.class).index();
            String value = getCell(cells, index).getValue();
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
                case "status" :
                    geographyStagingDetail.setStatus(value);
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
                    geographyStagingDetail.setLastModifiedBy(getCell(cells, index).getValue());
                    break;
                case "identifiers" :
                    geographyStagingDetail.setIdentifiers(getIdentifiers(value));
                    break;
                case "functionCodes" :
                    geographyStagingDetail.setFunctionCodes(getFunctionCodes(value));
                    break;
                case "alternateNames" :
                    geographyStagingDetail.setAlternateNames(getCell(cells, index).getValue());
                    break;
                case "action" :
                    geographyStagingDetail.setGeographyActionType(Enum.valueOf(GeographyActionType.class, value));
                    break;
            }
        }

        return geographyStagingDetail;
    }


    private boolean validateGeographyStagingDetail(GeographyStagingDetail detail) {
        //ignore if action is EXPORT
        if (detail.getGeographyActionType().equals(GeographyActionType.EXPORT)) {
            return false;
        }

        // validate details:  missing values, duplicate values, automatic rules
        if (detail.getGeographyType().equals(GeographyType.Country)) {
            countryValidator.validateGeographyStagingDetail(detail);
        } else if (detail.getGeographyType().equals(GeographyType.Subdivision)) {
            subdivisionValidator.validateGeographyStagingDetail(detail);
        } else if (detail.getGeographyType().equals(GeographyType.Location)) {
            locationValidator.validateGeographyStagingDetail(detail);
        }

        return true;
    }

    private static OffsetDateTime convertStringToDate(String value) {
        try {
            return DEFAULT_DATE_FORMATTER.parse(value).toInstant().atOffset(ZoneOffset.UTC);
        } catch (ParseException e) {
            e.printStackTrace();
            return OffsetDateTime.now();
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


    private String uploadFileInAmazonS3(File fileToUpload, String fileName) {
        String timeStamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("YYYYMMDDHHMM"));
        String yearDir = LocalDateTime.now().format(DateTimeFormatter.ofPattern("YYYY"));
        String s3FileName = fileName.substring(0, fileName.lastIndexOf('.')) + "-" + timeStamp + ".xlsx";
        String filePath =  Constants.S3_BUCKET_FOLDER + "/" + yearDir + "/" + s3FileName;
        amazonS3.putObject(geo_Management_s3_bucketName, filePath, fileToUpload);
        return s3FileName;
    }

    private String getS3FileLink(String s3FileName) {
        String yearDir = LocalDateTime.now().format(DateTimeFormatter.ofPattern("YYYY"));
        return Constants.HTTPS + geo_Management_s3_bucketName + Constants.S3_DOMAIN_NAME + "/"
                + Constants.S3_BUCKET_FOLDER + "/" + yearDir + "/" + s3FileName;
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

    private List<FunctionCode> getFunctionCodes(String value) {
        return null;
    }


    public GeographyStagingDetails getGeographyData(GeographyType geographyType, String fileName, GeographyImportStatus importStatus, int batchSize, String exclusiveStartKey) {
        GeographyStagingDetails details = geographyStagingDetailDao.getGeographyStagingDetails(geographyType, fileName, importStatus, batchSize, exclusiveStartKey);
        return details;
    }
}
