package com.inttra.mercury.manage.geography.services;

import com.google.common.base.Strings;
import com.google.common.collect.Iterables;
import com.google.common.io.Files;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cloudsdk.storage.api.StorageClient;
import com.inttra.mercury.excel.impl.Cell;
import com.inttra.mercury.excel.impl.Column;
import com.inttra.mercury.excel.impl.ExcelReader;
import com.inttra.mercury.excel.impl.ExcelRow;
import com.inttra.mercury.excel.impl.ExcelWriter;
import com.inttra.mercury.excel.impl.ResultSheet;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.manage.geography.model.ComparedGeographyDetail;
import com.inttra.mercury.manage.geography.model.Audit;
import com.inttra.mercury.manage.geography.model.Constants;
import com.inttra.mercury.manage.geography.model.CountryDetail;
import com.inttra.mercury.manage.geography.model.FunctionCode;
import com.inttra.mercury.manage.geography.model.GeographyActionType;
import com.inttra.mercury.manage.geography.model.FileImports;
import com.inttra.mercury.manage.geography.model.GeographyFileDetails;
import com.inttra.mercury.manage.geography.model.GeographyFileStatus;
import com.inttra.mercury.manage.geography.model.GeographyIdentifier;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetails;
import com.inttra.mercury.manage.geography.model.GeographyType;
import com.inttra.mercury.manage.geography.model.ImportedFileDetails;
import com.inttra.mercury.manage.geography.model.LocationDetail;
import com.inttra.mercury.manage.geography.model.SubdivisionDetail;
import com.inttra.mercury.manage.geography.persistence.GeographyFileDetailsDao;
import com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailDao;
import com.inttra.mercury.util.CollectionSupport;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.FileNameUtils;
import org.apache.commons.io.FileUtils;
import org.apache.poi.openxml4j.exceptions.NotOfficeXmlFileException;
import org.apache.poi.util.TempFile;

import jakarta.inject.Named;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.core.StreamingOutput;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.text.ParseException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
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

    private final ImportValidationService importValidationService;
    private final GeographyMasterService geographyMasterService;
    private final GeographyStagingDetailDao geographyStagingDetailDao;
    private final GeographyFileDetailsDao geographyFileDetailsDao;
    private final GeographyFileProcessService geographyFileProcessService;
    private final StorageClient s3Client;
    private final String geo_Management_s3_bucketName;
    private final GeographyStagingAuditService auditService;

    private final int FILE_DOWNLOAD_EXPIRATION_IN_MINUTES = 60 * 3; // 3 hours

    @Inject
    public GeographyManagementService(GeographyMasterService geographyMasterService,
                                      GeographyStagingAuditService auditService,
                                      GeographyStagingDetailDao geographyStagingDetailDao,
                                      GeographyFileDetailsDao geographyFileDetailsDao,
                                      GeographyFileProcessService geographyFileProcessService,
                                      StorageClient s3Client,
                                      ImportValidationService importValidationService,
                                      @Named(GEO_MANAGEMENT_FILE_STORAGE) String geo_Management_s3_bucketName) {
        this.importValidationService = importValidationService;
        this.geographyMasterService = geographyMasterService;
        this.geographyStagingDetailDao = geographyStagingDetailDao;
        this.geographyFileDetailsDao = geographyFileDetailsDao;
        this.geographyFileProcessService = geographyFileProcessService;
        this.s3Client = s3Client;
        this.geo_Management_s3_bucketName = geo_Management_s3_bucketName;
        this.auditService = auditService;
    }

    public StreamingOutput getGeographyDataToExport() {

        //create excel writer
        ExcelWriter excelWriter = new ExcelWriter();

        //write country data to Excel sheet
        excelWriter.writeToSheet(getCountryResultSheet());

        //write sub-division data to Excel sheet
        excelWriter.writeToSheet(getSubdivisionResultSheet());

        //write location data to Excel sheet
        //due to location data is more than 110k we are writing in chunks
        int counter = 0;        //counter for not iterate more than limit and avoid infinite iteration
        int offset = 0;         //location offset for fetch data from db

        while (counter <= MAX_ITERATIONS_FOR_EXPORTS) {
            counter++;
            ResultSheet locationBatchedResults = getLocationResultSheet(offset);
            if (locationBatchedResults.getResults() == null || locationBatchedResults.getResults().isEmpty()) {
                break;
            }
            excelWriter.writeToSheet(locationBatchedResults);
            offset = offset + locationBatchedResults.getResults().size();
        }

        return excelWriter.getWorkBookAsStreaming();
    }


    private ResultSheet getCountryResultSheet() {
        return ResultSheet.builder()
                .name(COUNTRY_SHEET_NAME)
                .rowsOffSet(ROW_OFFSET)
                .results(Collections.unmodifiableList(geographyMasterService.getAllCountry()))
                .headerClass(CountryDetail.class)
                .addHeaders(true)
                .build();
    }

    private ResultSheet getSubdivisionResultSheet() {
        return ResultSheet.builder()
                .name(SUBDIVISION_SHEET_NAME)
                .rowsOffSet(ROW_OFFSET)
                .results(Collections.unmodifiableList(geographyMasterService.getAllSubDivision()))
                .headerClass(SubdivisionDetail.class)
                .addHeaders(true)
                .build();
    }

    private ResultSheet getLocationResultSheet(int offset) {
        return ResultSheet.builder()
                .name(LOCATION_SHEET_NAME)
                .rowsOffSet(offset + 1)  // Row offset set is DB offset + 1
                .results(Collections.unmodifiableList(
                        geographyMasterService.getBatchedLocations(BATCH_SIZE_FOR_EXPORTS, offset)))
                .headerClass(LocationDetail.class)
                .addHeaders((offset == 0))
                .build();
    }

    public void uploadGeographyData(InttraPrincipal loggedInUser, InputStream fileInputStream, String fileName,
                                    long fileSizeInBytes) throws Exception {
        try {
            // Validate basic conditions
            validateFile(fileName, fileSizeInBytes);

            // create a temp file (will be purged after defined interval)
            File importFile = TempFile.createTempFile(UUID.randomUUID().toString(), ".xlsx");
            FileUtils.copyInputStreamToFile(fileInputStream, importFile);

            // Upload file to s3
            ImportedFileDetails importedFileDetails = uploadFileInAmazonS3(importFile, fileName);
            auditService.addGeographyStagingAudit(loggedInUser, importedFileDetails, "S3-Saved");

            // process imports and store the results in STAGED
            processImports(loggedInUser, importedFileDetails, importFile);
            auditService.addGeographyStagingAudit(loggedInUser, importedFileDetails, "Imported");

            // initiate record validations
            initiateImportValidations();

        } catch (NotOfficeXmlFileException e) {
            throw new IllegalArgumentException("Invalid file content. Only valid .xlsx file is allowed");
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            auditService.addGeographyStagingAudit(loggedInUser, fileName, ex.getMessage());
            throw ex;
        }
    }

    public void initiateImportValidations() {
        importValidationService.initiateValidation();
    }

    public List<Audit> findGeographyStagingAudit(@NotNull String auditType, String importStatus, String action,
                                                 String fileName, int limit, int offset) {
        List<Audit> auditEntries = auditService.findGeographyStagingAudit(auditType, importStatus, action, fileName,
                                                                          limit, offset);
        return auditEntries;
    }

    public String getUploadFilePresignedUrl(int stagingId, int auditId) {
        if (stagingId > 0) {
            Optional<GeographyStagingDetail> geographyStagingDetail = geographyStagingDetailDao.getGeographyStagingDetail(
                    stagingId);
            if (geographyStagingDetail.isEmpty()) {
                throw new NotFoundException("No records found for staging id: " + stagingId);
            }
            return getS3SignedUrl(geographyStagingDetail.get().getImportFileLocation());
        }

        if (auditId > 0) {
            Optional<Audit> audit = auditService.getGeographyStagingAudit(auditId);
            if (audit.isEmpty()) {
                throw new NotFoundException("No records found for Audit id: " + stagingId);
            }
            return getS3SignedUrl(audit.get().getImportFileLocation());
        }

        throw new IllegalArgumentException("At least one id should be positive");
    }

    public void processImports(InttraPrincipal loggedInUser, ImportedFileDetails importedFileDetails, File importFile) {
        try (ExcelReader reader = ExcelReader.getNewInstance(importFile)) {
            for (GeographyType geographyType : Arrays.asList(GeographyType.Country, GeographyType.Subdivision,
                                                             GeographyType.Location)) {
                reader.processSheet(geographyType.getExcelSheetName(),
                                    getExcelRowConsumer(loggedInUser, importedFileDetails, geographyType));
            }
        } catch (NotOfficeXmlFileException e) {
            throw new IllegalArgumentException("Invalid file content. Only valid .xlsx file is allowed");
        } catch (IllegalArgumentException e) {
            log.error("Error during file import", e);
            throw e;
        } catch (Exception ex) {
            log.error("Error during file import", ex);
            throw new ProcessingException(ex);
        }
    }

    private Consumer<ExcelRow> getExcelRowConsumer(InttraPrincipal loggedInUser, ImportedFileDetails importedFileDetails,
                                                   GeographyType geographyType) {
        return (row) -> {
            // Row number 0 is Header row.
            if (row.getRowNumber() == 0 && !validateSheetColumn(row, geographyType)) {
                throw new IllegalArgumentException("File sheet " + geographyType.getExcelSheetName() + " not having expected column structure");
            } else if (row.getRowNumber() > 0) {
                GeographyStagingDetail geographyStagingDetail = getGeographyStagingDetail(row, geographyType);
                if (GeographyActionType.ADD.equals(geographyStagingDetail.getGeographyActionType())) {
                    geographyStagingDetail.setCreatedBy(loggedInUser.calcFullName());
                    geographyStagingDetail.setCreatedDate(new Date());
                }
                geographyStagingDetail.setLastModifiedBy(loggedInUser.calcFullName());
                geographyStagingDetail.setLastModifiedDate(new Date());
                geographyStagingDetail.setImportStatus(GeographyImportStatus.STAGED);
                geographyStagingDetail.setFileName(importedFileDetails.getFileName());
                geographyStagingDetail.setImportFileLocation(importedFileDetails.getS3FileLocation());

                if (!GeographyActionType.EXPORT.equals(geographyStagingDetail.getGeographyActionType())) {
                    geographyStagingDetailDao.insertGeographyStagingDetail(geographyStagingDetail);
                }
            }
        };
    }

    private boolean validateSheetColumn(ExcelRow row, GeographyType geographyType) {
        List<String> columnNames = new ArrayList<>();
        for (Field field : geographyType.getMappingHeaderClass().getDeclaredFields()) {
            Column columnAnnotation = field.getAnnotation(Column.class);
            if (columnAnnotation != null && !Strings.isNullOrEmpty(columnAnnotation.header())) {
               columnNames.add(columnAnnotation.header());
            }
        }

        return row.getCells().size() == columnNames.size() && validateColumnStructure(row, columnNames);
    }

    private boolean validateColumnStructure(ExcelRow row, List<String> columns) {
        if (row == null && columns.isEmpty()) {
            return false;
        } else {
            for (Cell cell: row.getCells()) {
                if (!CollectionSupport.collectionHas(columns, cell.getValue())) {
                    return false;
                };
            }
            return true;
        }
    }

    private Cell getCell(List<Cell> cells, int index) {
        return Iterables.tryFind(cells,
                                 cell -> (Character.getNumericValue(cell.getCellReference().charAt(0)) - 10) == index)
                .or(new Cell(null, null));
    }

    private GeographyStagingDetail getGeographyStagingDetail(ExcelRow row, GeographyType geographyType) {
        GeographyStagingDetail geographyStagingDetail = GeographyStagingDetail.builder()
                .importStatus(GeographyImportStatus.STAGED)
                .geographyType(geographyType)
                .build();

        for (Field field : geographyType.getMappingHeaderClass().getDeclaredFields()) {
            if (Modifier.toString(field.getModifiers()).indexOf("static") > 0) { //ignore static object field like "__$lineHits$__"
                continue;
            }
            int index = field.getAnnotation(Column.class).index();
            String value = getCell(row.getCells(), index).getValue();
            switch (field.getName()) {
                case "countryId":
                case "countryReferenceId":
                    geographyStagingDetail.setCountryId(convertToInteger(value));
                    break;
                case "subdivisionId":
                case "subdivisionReferenceId":
                    geographyStagingDetail.setSubdivisionId(convertToInteger(value));
                    break;
                case "locationId":
                    geographyStagingDetail.setLocationId(convertToInteger(value));
                    break;
                case "standardName":
                    geographyStagingDetail.setStandardName(value);
                    break;
                case "createdDate":
                    geographyStagingDetail.setCreatedDate(convertStringToDate(value));
                    break;
                case "createdBy":
                    geographyStagingDetail.setCreatedBy(value);
                    break;
                case "lastModifiedDate":
                    geographyStagingDetail.setLastModifiedDate(convertStringToDate(value));
                    break;
                case "lastModifiedBy":
                    geographyStagingDetail.setLastModifiedBy(value);
                    break;
                case "identifiers":
                    geographyStagingDetail.setIdentifiers(getIdentifiers(value));
                    break;
                case "functionCodes":
                    geographyStagingDetail.setFunctionCodes(getFunctionCodes(value));
                    break;
                case "alternateNames":
                    geographyStagingDetail.setAlternateNames(
                            Strings.isNullOrEmpty(value) ? Collections.emptyList() : Arrays.stream(value.split("\\|"))
                                    .collect(Collectors.toList()));
                    break;
                case "action":
                    geographyStagingDetail.setGeographyActionType(GeographyActionType.fromAttribute(value));
                    break;
            }
        }

        return geographyStagingDetail;
    }

    private Integer convertToInteger(String value) {
        try {
            return value != null ? Integer.parseInt(value) : null;
        }
        catch (NumberFormatException ex){
            return 0;
        }

    }

    private static Date convertStringToDate(String value) {
        try {
            return Date.from(DEFAULT_DATE_FORMATTER.parse(value).toInstant());
        } catch (ParseException e) {
            return null;
        }
    }


    public void validateFile(String fileName, long fileSizeInBytes) {
        // Reject empty uploads upfront
        if (fileSizeInBytes <= 0) {
            throw new IllegalArgumentException("File is empty. Please upload a non-empty .xlsx file.");
        }
        if (fileSizeInBytes > MAX_UPLOAD_FILE_SIZE) {
            throw new IllegalArgumentException("File size should be less than 20MB");
        }

        if (!ALLOWED_UPLOAD_FILE_EXTENSION.equalsIgnoreCase(FileNameUtils.getExtension(fileName))) {
            throw new IllegalArgumentException(
                    "Invalid file extension. Only " + ALLOWED_UPLOAD_FILE_EXTENSION + " files are allowed");
        }
    }

    private boolean isDuplicateStagingFileName(String fileName) {
        List<String> existingFileNames = geographyStagingDetailDao.getDistinctFileName();
        return existingFileNames.stream().anyMatch(name -> name.equalsIgnoreCase(fileName));
    }


    public ImportedFileDetails uploadFileInAmazonS3(File fileToUpload, String fileName) {
        try {
            final String filePath = String.format("%s/%s", Constants.S3_BUCKET_FOLDER, fileName);
            try (final InputStream inputStream = new FileInputStream(fileToUpload)) {
                s3Client.putObject(geo_Management_s3_bucketName, filePath, inputStream, fileToUpload.length());
            }
            return ImportedFileDetails.builder().fileName(fileName).s3FileLocation(filePath).build();
        } catch (Exception ex) {
            log.error("Error while uploading file : " + fileName, ex);
            throw new RuntimeException(ex);
        }
    }

    private List<GeographyIdentifier> getIdentifiers(String value) {
        List<GeographyIdentifier> results = new ArrayList<>();
        String[] identifiers = value.split("\\|");
        for (String identifier : identifiers) {
            String[] typeAndValue = identifier.split("-");
            if (typeAndValue.length == 2) {
                results.add(GeographyIdentifier.builder().type(typeAndValue[0]).value(typeAndValue[1]).build());
            } else if (typeAndValue.length == 1) {
                results.add(GeographyIdentifier.builder().type(typeAndValue[0]).build());
            }
        }
        return results;
    }

    private List<FunctionCode> getFunctionCodes(String value) {
        List<FunctionCode> results = new ArrayList<>();
        if(!Strings.isNullOrEmpty(value)) {
            String[] functionCodes = value.split("\\|");
            for (String functionCode : functionCodes) {
                results.add(FunctionCode.fromFunctionCode(functionCode));
            }
        }
        return results;
    }


    public GeographyStagingDetails getGeographyData(GeographyType geographyType, String fileName,
                                                    GeographyImportStatus importStatus, int batchSize, int offset) {
        GeographyStagingDetails details = geographyStagingDetailDao.getGeographyStagingDetails(geographyType, fileName,
                                                                                               importStatus, batchSize,
                                                                                               offset);
        return details;
    }

    public ComparedGeographyDetail getComparedGeographyData(int stagingId) throws IOException {

        Optional<GeographyStagingDetail> stagingDetail = geographyStagingDetailDao.getGeographyStagingDetail(stagingId);
        if (stagingDetail.isPresent() && !GeographyImportStatus.FAILED.equals(stagingDetail.get().getImportStatus())) {
            return ComparedGeographyDetail.builder()
                    .stagingDetail(stagingDetail.get())
                    .masterDetail(getMasterDetail(stagingDetail.get().getGeographyEntityId(), stagingDetail.get().getGeographyType()))
                    .build();
        }
        throw new IllegalArgumentException("Invalid Geography Staging Detail");
    }

    private GeographyStagingDetail getMasterDetail(Integer geographyEntityId,
                                                   GeographyType geographyType) throws IOException {
        switch (geographyType) {
            case Country:
                Optional<Country> country = geographyMasterService.getCountryById(geographyEntityId);
                return (country.isPresent()) ? GeographyStagingDetail.buildWithCountry(country.get()).build() : null;

            case Subdivision:
                Optional<Subdivision> subdivision = geographyMasterService.getSubdivisionById(geographyEntityId);
                return (subdivision.isPresent()) ? GeographyStagingDetail.buildWithSubdivision(subdivision.get()).build() : null;

            case Location:
                Optional<Location> location = geographyMasterService.getLocationById(geographyEntityId);
                return (location.isPresent()) ? GeographyStagingDetail.buildWithLocation(location.get()).build() : null;

            default:
                throw new IllegalArgumentException("Invalid Geography Type");
        }
    }

    private String getS3SignedUrl(String objectKey) {
        try {
            return s3Client.generatePresignedUrl(
                geo_Management_s3_bucketName, 
                objectKey,
                Duration.ofMinutes(FILE_DOWNLOAD_EXPIRATION_IN_MINUTES),
                null
            );
        } catch (Exception ex) {
            log.error("Error while generating S3 pre-signed url ", ex);
            return null;
        }
    }


    /**
     * To import geography excel file
     *
     * @param loggedInUser
     * @param fileInputStream
     * @param fileName
     * @param fileSizeInBytes
     * @return
     * @throws Exception
     * */
    public void uploadGeographyFile(InttraPrincipal loggedInUser, InputStream fileInputStream, String fileName,
                                    long fileSizeInBytes) throws Exception {

        /*
         * 1. Build fileDetails obj using GeographyFileDetails Pojo based on information
         * 2. check GeographyFileDetails is valid --> fileDetails.isvalid()
         * 3. create a temp file (will be purged after defined interval)
         * 4. Upload file to s3 --> uploadFileInAmazonS3(fileDetails, file)
         * 5. Save geography file Details -->  geographyFileDetailsService.insertGeographyFileDetails(fileDetails)
         * 6. initiate File process async process. --> initiateProcessFile(loggedInUser, fileDetails, file)
         * */

        GeographyFileDetails importedFileDetails = GeographyFileDetails.builder()
                .fileName(fileName)
                .importUser(loggedInUser.calcFullName())
                .status(GeographyFileStatus.SUBMITTED)
                .build();

        validateFile(fileName, fileSizeInBytes);

        // create a temp file (will be purged after defined interval)
        File importFile = TempFile.createTempFile(UUID.randomUUID().toString(), ".xlsx");
        FileUtils.copyInputStreamToFile(fileInputStream, importFile);

        // Validate that the file has content after copying
        if (!importFile.exists() || importFile.length() == 0) {
            throw new IllegalArgumentException("Failed to write file content. File is empty or does not exist.");
        }

        uploadFile(importedFileDetails, importFile);

        geographyFileDetailsDao.insertGeographyFileDetails(importedFileDetails);
        initiateProcessFile(loggedInUser, importedFileDetails, importFile);
    }


    /**
     * To initiate async process of geography file
     *
     * @param fileDetails
     * @param file
     * @return
     * */
    public void initiateProcessFile(InttraPrincipal loggedInUser, GeographyFileDetails fileDetails, File file) throws Exception {
        /*
        *  initiate file reading and validating record process
        * */
        CompletableFuture.runAsync(() -> geographyFileProcessService.processFileImports(loggedInUser.calcFullName(), fileDetails.getFileId(), file));
    }


    /**
     * To get all files details
     *
     * @param batchSize
     * @param offset
     * @return list of GeographyFileDetails
     * */
    public FileImports getAllGeographyFiles(int batchSize, int offset) {
        return geographyFileDetailsDao.getAllGeographyFiles(batchSize, offset);
    }


    /**
     * To reprocess record of geography file which is not completed.
     *
     * @param loggedInUser
     * @param fileId
     * @return
     * @throws Exception
     * */
    public void reprocessFile(InttraPrincipal loggedInUser, Integer fileId) throws Exception {

        /*
         * 1. verify file is already completed process or not
         *      --> check file status is SUBMITTED
         *              if not throw error "File is processed and completed already"
         *      --> check any record from file is not in (FAILED, SUCCEED)
         *              if not throw error "All file records are processed and completed already"
         * 2. Build fileDetails obj using GeographyFileDetails Pojo based on information
         * 3. fetch file from s3 bucket -> getS3SignedUrl(file path)
         * 4. update fileDetails status as SUBMITTED
         * 5. initiate File process async process. --> initiateProcessFile(fileDetails, file)
         * */
    }


    /**
     * To export geography excel file based on fileID
     * Response will be streaming file data
     *
     * @param fileId
     * @return StreamingOutput
     * */
    public StreamingOutput getGeographyDataToExport(Integer fileId) {

        /*
        * 1. create excel writer
        *   try to write in chunks.
        * 2. get & write country data to Excel sheet
        *       --> GeographyStagingDetailDao.getAllCountry(fileId)
        * 3. get & write sub-division data to Excel sheet
        *       --> GeographyStagingDetailDao.getAllSubDivision(fileId)
        * 4. get & write location data to Excel sheet
        *       --> GeographyStagingDetailDao.getAllLocation(fileId)
        * return getWorkBookAsStreaming()
        * */
        //create excel writer
        ExcelWriter excelWriter = new ExcelWriter();

        //write country data to Excel sheet
        excelWriter.writeToSheet(getCountryResultSheet(fileId));
        excelWriter.writeToSheet(getSubdivisionResultSheet(fileId));
        excelWriter.writeToSheet(getLocationResultSheet(fileId));

        return excelWriter.getWorkBookAsStreaming();
    }

    private ResultSheet getCountryResultSheet(Integer fileId) {
        return ResultSheet.builder()
                .name(COUNTRY_SHEET_NAME)
                .rowsOffSet(ROW_OFFSET)
                .results(Collections.unmodifiableList(geographyStagingDetailDao.getAllCountry(fileId)))
                .headerClass(CountryDetail.class)
                .addHeaders(true)
                .build();
    }

    private ResultSheet getSubdivisionResultSheet(Integer fileId) {
        return ResultSheet.builder()
                .name(SUBDIVISION_SHEET_NAME)
                .rowsOffSet(ROW_OFFSET)
                .results(Collections.unmodifiableList(geographyStagingDetailDao.getAllSubDivision(fileId)))
                .headerClass(SubdivisionDetail.class)
                .addHeaders(true)
                .build();
    }

    private ResultSheet getLocationResultSheet(Integer fileId) {
        return ResultSheet.builder()
                .name(LOCATION_SHEET_NAME)
                .rowsOffSet(ROW_OFFSET)
                .results(Collections.unmodifiableList(geographyStagingDetailDao.getAllLocation(fileId)))
                .headerClass(LocationDetail.class)
                .addHeaders(true)
                .build();
    }


    /**
     * To upload geography file in s3 bucket
     *
     * @param fileDetails
     * @param file
     * @return
     * */
    private void uploadFile(GeographyFileDetails fileDetails, File file) {
        /*
        * 1. Add time stamp to file name
        * 2. Upload file in amazon s3
        * 3. Setting file display name and s3 path to fileDetails
        * */

        final String s3FileName = String.format("%s-%s.xlsx", Files.getNameWithoutExtension(fileDetails.getFileName()),
                                          LocalDateTime.now(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("YYYYMMddHHmmss")));
        final String filePath = String.format("%s/%s/%s", Constants.S3_BUCKET_FOLDER,
                                        LocalDateTime.now().format(DateTimeFormatter.ofPattern("YYYY")),
                                        s3FileName);

        // Validate file exists and has content before attempting upload
        if (!file.exists()) {
            throw new IllegalArgumentException("File does not exist: " + file.getAbsolutePath());
        }
        if (file.length() == 0) {
            throw new IllegalArgumentException("File is empty: " + file.getAbsolutePath());
        }

        try {
            // Prefer file-based upload to avoid InputStream mark/reset/availability pitfalls
            s3Client.putObject(geo_Management_s3_bucketName, filePath, file);
        } catch (Exception ex) {
            log.error("Error while uploading file to S3: " + s3FileName + ", file size: " + file.length(), ex);
            throw new RuntimeException("Failed to upload file to S3", ex);
        }

        fileDetails.setFileDisplayName(s3FileName);
        fileDetails.setFileS3Path(filePath);
    }

    public String getGeographyFileName(Integer fileId) {
        GeographyFileDetails fileDetails = this.geographyFileDetailsDao.getGeographyFileDetailsById(fileId);

        if (fileDetails != null) {
            return fileDetails.getFileDisplayName();
        }
        throw new IllegalArgumentException("Given file id is not exist");
    }

}