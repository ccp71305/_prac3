package com.inttra.mercury.manage.geography.services;

import com.google.common.base.Strings;
import com.google.common.collect.Iterables;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.excel.impl.Cell;
import com.inttra.mercury.excel.impl.Column;
import com.inttra.mercury.excel.impl.ExcelReader;
import com.inttra.mercury.excel.impl.ExcelRow;
import com.inttra.mercury.manage.geography.model.FunctionCode;
import com.inttra.mercury.manage.geography.model.GeographyActionType;
import com.inttra.mercury.manage.geography.model.GeographyFileDetails;
import com.inttra.mercury.manage.geography.model.GeographyFileStatus;
import com.inttra.mercury.manage.geography.model.GeographyIdentifier;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.GeographyType;
import com.inttra.mercury.manage.geography.persistence.GeographyFileDetailsDao;
import com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailDao;
import com.inttra.mercury.util.CollectionSupport;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.ProcessingException;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static com.inttra.mercury.excel.impl.Constants.DEFAULT_DATE_FORMATTER;


@Slf4j
public class GeographyFileProcessService {

    private final GeographyFileDetailsDao geographyFileDetailsDao;
    private final GeographyStagingDetailDao geographyStagingDetailDao;
    private final ImportValidator validatorService;
    private final GeographyMasterService importerService;

    private boolean allFileRecordSuccess;

    @Inject
    GeographyFileProcessService(GeographyFileDetailsDao geographyFileDetailsDao,
                                GeographyStagingDetailDao geographyStagingDetailDao,
                                ImportValidator validatorService,
                                GeographyMasterService importerService) {
        this.geographyFileDetailsDao = geographyFileDetailsDao;
        this.geographyStagingDetailDao = geographyStagingDetailDao;
        this.validatorService = validatorService;
        this.importerService = importerService;
    }


    /**
     * To initiate async process of geography file
     *
     * @param fileDetails
     * @param file
     * @return
     * */
    public void initiateProcessFile(InttraPrincipal loggedInUser, GeographyFileDetails fileDetails, File file) {
        /*
         *  initiate file reading and validating record process
         * */
        CompletableFuture.runAsync(() -> initiateProcessImports(loggedInUser, fileDetails, file));
    }

    /**
     * Read and Process of geography file
     *
     * @param fileDetails
     * @param file
     * @return
     * */
    private void initiateProcessImports(InttraPrincipal loggedInUser, GeographyFileDetails fileDetails, File file) {

        /*
         * 1. to keep track of file record passed / fail --> set allFileRecordSuccess true.
         * 2. update file detail status as PROCESSING
         *      --> this.updateGeographyFileStatus(fileDetails, PROCESSING)
         * 3. start reading file using ExcelReader.
         * 4. read & process one by one sheets Country, Subdivision, Location --> call readAndSaveFileRecord()
         * 5. after all sheet read.
         *      --> if allFileRecordSuccess = true --> set fileDetails status COMPLETED
         *      --> if allFileRecordSuccess = false --> set fileDetails status COMPLETED_WITH_FAILURES
         *      --> update fileDetails
         * 6. if any error catch
         *      --> update file detail status as FAILED
         * */

        this.allFileRecordSuccess = true;

        updateGeographyFileStatus(fileDetails, GeographyFileStatus.PROCESSING);

        try (ExcelReader reader = ExcelReader.getNewInstance(file)) {
            for (GeographyType geographyType : Arrays.asList(GeographyType.Country,
                                                             GeographyType.Subdivision,
                                                             GeographyType.Location)) {
                reader.processSheet(geographyType.getExcelSheetName(), readAndSaveFileRecord(fileDetails, geographyType));
            }

            // update file detail status based on all record passed / failed
            if (this.allFileRecordSuccess) {
                updateGeographyFileStatus(fileDetails, GeographyFileStatus.COMPLETED);
            } else {
                updateGeographyFileStatus(fileDetails, GeographyFileStatus.COMPLETED_WITH_FAILURES);
            }

        } catch (Exception ex) {
            log.error("Error during file import", ex);
            updateGeographyFileStatus(fileDetails, GeographyFileStatus.FAILED);
            throw new ProcessingException(ex);
        }
    }

    /**
     * Read and save file record.
     *
     * @param fileDetails
     * @param geographyType
     * @return
     * */
    private Consumer<ExcelRow> readAndSaveFileRecord(GeographyFileDetails fileDetails, GeographyType geographyType) {

        /*
         * 1. validate Sheet Columns --> geographyStagingDetailService.validateSheetColumn(row, geographyType)
         * 2. build GeographyStagingDetail obj using ExcelRow & GeographyType
         * 3. if Action is not EXPORT
         *      --> save and get GeographyStagingDetail -> saveGeographyStagingDetail(geographyStagingDetail);
         *      --> validate detail -> validateGeographyStagingDetail(geographyStagingDetail);
         *      --> update detail -> geographyStagingDetailDao.updateValidationStatus(geographyStagingDetail);
         *      --> if detail status is PROCESSING
         *          --> import detail in master db -> importGeographyStagingDetail(geographyStagingDetail);
         * */
        return (row) -> {
            // Row number 0 is Header row.
            if (row.getRowNumber() == 0 && !validateSheetColumn(row, geographyType)) {
                throw new IllegalArgumentException("File sheet " + geographyType.getExcelSheetName() + " not having expected column structure");
            } else if (row.getRowNumber() > 0) {
                GeographyStagingDetail geographyStagingDetail = getGeographyStagingDetail(row, geographyType, fileDetails);

                // insert staging details with ImportStatus = STAGED;
                if (!GeographyActionType.EXPORT.equals(geographyStagingDetail.getGeographyActionType())) {
                    Optional<GeographyStagingDetail> savedDetails = saveGeographyStagingDetail(geographyStagingDetail);

                    if (savedDetails.isPresent()) {
                        // check validation and update status accordingly
                        validateGeographyStagingDetail(savedDetails.get());

                        System.out.println("ImportStatus --> " + savedDetails.get().getImportStatus() + " -- " + savedDetails.get().getStandardName());
                        // import in master db if status is PROCESSING
                        if (GeographyImportStatus.PROCESSING.equals(savedDetails.get().getImportStatus())) {
                            importGeographyStagingDetail(savedDetails.get());
                        }
                    }
                }
            }
        };
    }


    /**
     * save GeographyStagingDetail
     *
     * @param geographyStagingDetail
     * @return GeographyStagingDetail
     * */
    private Optional<GeographyStagingDetail> saveGeographyStagingDetail(GeographyStagingDetail geographyStagingDetail) {
        /*
        * 1. insert geographyStagingDetail
        *       --> geographyStagingDetailDao.insertGeographyStagingDetail(geographyStagingDetail);
        * 2. get geographyStagingDetail by param
        *       --> geographyStagingDetailDao.get(geographyStagingDetail);
        * */
        geographyStagingDetailDao.insertGeographyStagingDetail(geographyStagingDetail);
        return geographyStagingDetailDao.getLatestGeographyStagingDetail(geographyStagingDetail.getGeographyType(), geographyStagingDetail.getStandardName());
    }

    /**
     * validate file record.
     *
     * @param geographyStagingDetail
     * @return
     * */
    private void validateGeographyStagingDetail(GeographyStagingDetail geographyStagingDetail) {
        /*
        * validate record --> validatorService.validate(geographyStagingDetail)
        *   1. if valid set detail status as PROCESSING
        *   2. if not valid set allFileRecordSuccess false. to set flag for any failed record.
        * */

        if(validatorService.validate(geographyStagingDetail)) {
            geographyStagingDetail.setImportStatus(GeographyImportStatus.PROCESSING);
            geographyStagingDetail.setImportStatusReason(null);
        } else {
            this.allFileRecordSuccess = false;
        }
        geographyStagingDetailDao.updateValidationStatus(geographyStagingDetail);
    }


    /**
     * save file record in master db
     *
     * @param geographyStagingDetail
     * @return
     * @throws Exception
     * */
    private void importGeographyStagingDetail(GeographyStagingDetail geographyStagingDetail) {
        /*
        * 1. import geography detail
        * 2. update detail's import status based on import success or failed
        * */

        boolean importResult = importerService.importGeographyStagingDetail(geographyStagingDetail);

        // update Geography Staging Detail status based on import in master db passed/ failed.
        geographyStagingDetail.setImportStatus(importResult ? GeographyImportStatus.SUCCEED : GeographyImportStatus.FAILED);
        geographyStagingDetailDao.updateValidationStatus(geographyStagingDetail);
    }

    /**
     * To insert GeographyFileDetails
     *
     * @param fileDetails
     * @return Optional<GeographyFileDetails>
     * */
    private Optional<GeographyFileDetails> insertGeographyFileDetails(GeographyFileDetails fileDetails) {
        /*
         * insert GeographyFileDetails
         * get GeographyFileDetails by unique file name (due to we append timestamp in file name)
         * */
        this.geographyFileDetailsDao.insertGeographyFileDetails(fileDetails);
        return Optional.ofNullable(this.geographyFileDetailsDao.getGeographyFileDetailsByName(fileDetails.getFileDisplayName()));
    }

    /**
     * To update geography file status
     *
     * @param fileDetails
     * @return
     * */
    private void updateGeographyFileStatus(GeographyFileDetails fileDetails, GeographyFileStatus status) {
        /*
         * set status to file details
         * update GeographyFileDetails
         * */
        fileDetails.setStatus(status);
        this.geographyFileDetailsDao.updateGeographyFileStatus(fileDetails);
    }


    /*
    * methods moved form GeographyManagementService
    * */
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

    private GeographyStagingDetail getGeographyStagingDetail(ExcelRow row, GeographyType geographyType, GeographyFileDetails fileDetails) {
        GeographyStagingDetail geographyStagingDetail = GeographyStagingDetail.builder()
                .importStatus(GeographyImportStatus.STAGED)
                .geographyType(geographyType)
                .importStatus(GeographyImportStatus.STAGED)
                .fileName(fileDetails.getFileDisplayName())
                .fileId(fileDetails.getFileId())
                .importFileLocation(fileDetails.getFileS3Path())
                .lastModifiedBy(fileDetails.getImportUser())
                .lastModifiedDate(new Date())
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

        if (GeographyActionType.ADD.equals(geographyStagingDetail.getGeographyActionType())) {
            geographyStagingDetail.setCreatedBy(fileDetails.getImportUser());
            geographyStagingDetail.setCreatedDate(new Date());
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

}
