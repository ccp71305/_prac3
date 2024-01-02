package com.inttra.mercury.manage.geography.services;

import com.google.common.base.Strings;
import com.google.common.collect.Iterables;
import com.google.inject.Inject;
import com.inttra.mercury.excel.impl.Cell;
import com.inttra.mercury.excel.impl.Column;
import com.inttra.mercury.excel.impl.ExcelReader;
import com.inttra.mercury.excel.impl.ExcelRow;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.manage.geography.model.Constants;
import com.inttra.mercury.manage.geography.model.FunctionCode;
import com.inttra.mercury.manage.geography.model.GeographyActionType;
import com.inttra.mercury.manage.geography.model.GeographyFileStatus;
import com.inttra.mercury.manage.geography.model.GeographyIdentifier;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.GeographyType;
import com.inttra.mercury.manage.geography.persistence.GeographyFileDetailsDao;
import com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailDao;
import com.inttra.mercury.util.CollectionSupport;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;

import jakarta.ws.rs.ProcessingException;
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
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static com.inttra.mercury.excel.impl.Constants.DEFAULT_DATE_FORMATTER;
import static com.inttra.mercury.excel.impl.Constants.EXCEL_DATE_FORMATTER;


@Slf4j
public class GeographyFileProcessService {

    private final GeographyFileDetailsDao geographyFileDetailsDao;
    private final GeographyStagingDetailDao geographyStagingDetailDao;
    private final ImportValidator validatorService;
    private final GeographyMasterService masterService;


    @Inject
    GeographyFileProcessService(GeographyFileDetailsDao geographyFileDetailsDao,
                                GeographyStagingDetailDao geographyStagingDetailDao,
                                ImportValidator validatorService,
                                GeographyMasterService masterService) {
        this.geographyFileDetailsDao = geographyFileDetailsDao;
        this.geographyStagingDetailDao = geographyStagingDetailDao;
        this.validatorService = validatorService;
        this.masterService = masterService;
    }


    /**
     * Read and Process of geography file
     *
     * @param loggedInUserName
     * @param fileId
     * @param file
     * @return
     * */
    public void processFileImports(String loggedInUserName, Integer fileId, File file) {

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

        updateFileStatus(fileId, GeographyFileStatus.PROCESSING);

        try (ExcelReader reader = ExcelReader.getNewInstance(file)) {
            for (GeographyType geographyType : Arrays.asList(GeographyType.Country,
                                                             GeographyType.Subdivision,
                                                             GeographyType.Location)) {
                reader.processSheet(geographyType.getExcelSheetName(), readAndSaveFileRecord(loggedInUserName, fileId, geographyType));
            }

            // update file detail status based on all record passed / failed
            GeographyFileStatus updateStatus = geographyStagingDetailDao.hasAllRecordsImported(fileId) ?
                    GeographyFileStatus.COMPLETED :  GeographyFileStatus.COMPLETED_WITH_FAILURES;
            updateFileStatus(fileId, updateStatus);

        } catch (Exception ex) {
            log.error("Error during file import", ex);
            updateFileStatus(fileId, GeographyFileStatus.FAILED);
            throw new ProcessingException(ex);
        }
    }

    /**
     * Read and save file record.
     *
     * @param loggedInUserName
     * @param fileId
     * @param geographyType
     * @return
     * */
    private Consumer<ExcelRow> readAndSaveFileRecord(String loggedInUserName, Integer fileId, GeographyType geographyType) {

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
                GeographyStagingDetail geographyStagingDetail = getGeographyStagingDetail(row, geographyType, fileId, loggedInUserName);

                if (!GeographyActionType.EXPORT.equals(geographyStagingDetail.getGeographyActionType())) {
                    try {
                        saveGeographyStagingDetail(geographyStagingDetail);

                        if(validatorService.validate(geographyStagingDetail) &&
                                GeographyImportStatus.STAGED.equals(geographyStagingDetail.getImportStatus())) {
                            importGeographyStagingDetail(geographyStagingDetail);
                            if (GeographyActionType.ADD.equals(geographyStagingDetail.getGeographyActionType())) {
                                updateEntityId(geographyStagingDetail);
                            }
                        }

                    } catch (Exception e) {
                        log.error("Error : " + e.getMessage());
                        geographyStagingDetail.setImportStatus(GeographyImportStatus.FAILED);
                        geographyStagingDetail.setImportStatusReason(e.getMessage());
                    }
                    geographyStagingDetailDao.updateValidationStatus(geographyStagingDetail);
                }
            }
        };
    }

    private void updateEntityId(GeographyStagingDetail geographyStagingDetail) {
        geographyStagingDetailDao.updateEntityId(geographyStagingDetail);
    }


    /**
     * save GeographyStagingDetail
     *
     * @param geographyStagingDetail
     * @return GeographyStagingDetail
     * */
    private void saveGeographyStagingDetail(GeographyStagingDetail geographyStagingDetail) throws Exception {
        /*
        * 1. insert geographyStagingDetail
        *       --> geographyStagingDetailDao.insertGeographyStagingDetail(geographyStagingDetail);
        * 2. get geographyStagingDetail by param
        *       --> geographyStagingDetailDao.get(geographyStagingDetail);
        * */
        validStandardNameLength(geographyStagingDetail);
        geographyStagingDetailDao.insertGeographyStagingDetail(geographyStagingDetail);
    }

    private void validStandardNameLength(GeographyStagingDetail detail) {
        if (!Strings.isNullOrEmpty(detail.getStandardName()) && detail.getStandardName().length() > 256) {
            detail.setStandardName(detail.getStandardName().substring(0, 256));
            int validLength = GeographyType.Location.equals(detail.getGeographyType()) ? 256 : 70;
            detail.setImportStatusReason(String.format(Constants.FAILED_REASON_INVALID_STANDARD_NAME_LENGTH, validLength));
            detail.setImportStatus(GeographyImportStatus.FAILED);
        }
    }


    private void updateFileStatus(Integer fileId, GeographyFileStatus status) {
        this.geographyFileDetailsDao.updateGeographyFileStatus(fileId, status);
    }


    /**
     * save file record in master db
     *
     * @param geographyStagingDetail
     * @return
     * @throws Exception
     * */
    private void importGeographyStagingDetail(GeographyStagingDetail geographyStagingDetail) throws Exception {
        /*
        * 1. import geography detail
        * 2. update detail's import status based on import success or failed
        * */
        masterService.importGeographyStagingDetail(geographyStagingDetail);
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

    private GeographyStagingDetail getGeographyStagingDetail(ExcelRow row, GeographyType geographyType, Integer fileId, String loggedInUserName) {
        GeographyStagingDetail geographyStagingDetail = GeographyStagingDetail.builder()
                .importStatus(GeographyImportStatus.STAGED)
                .geographyType(geographyType)
                .fileId(fileId)
                .lastModifiedBy(loggedInUserName)
                .lastModifiedDate(new Date())
                .build();

        String countryId = null;
        String subdivisionId = null;
        String locationId = null;
        try {
            for (Field field : geographyType.getMappingHeaderClass().getDeclaredFields()) {
                if (Modifier.toString(field.getModifiers()).indexOf("static") > 0) { //ignore static object field like "__$lineHits$__"
                    continue;
                }
                int index = field.getAnnotation(Column.class).index();
                String value = getCell(row.getCells(), index).getValue();
                switch (field.getName()) {
                    case "countryId":
                    case "countryReferenceId":
                        countryId = value;
                        break;
                    case "subdivisionId":
                    case "subdivisionReferenceId":
                        subdivisionId = value;
                        break;
                    case "locationId":
                        locationId = value;
                        break;
                    case "standardName":
                        geographyStagingDetail.setStandardName(!(Strings.isNullOrEmpty(value) || StringUtils.isBlank(value) )? value : "");
                        break;
                    case "status":
                        geographyStagingDetail.setStatus(!(Strings.isNullOrEmpty(value) || StringUtils.isBlank(value) )? value : "active");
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
                    case "createdDate":
                        geographyStagingDetail.setCreatedDate(convertStringToDate(value));
                        break;
                    case "createdBy":
                        geographyStagingDetail.setCreatedBy(value);
                        break;

                    case "comment1":
                        geographyStagingDetail.setComment1(trimCommentTo512Char(value));
                        break;
                    case "comment2":
                        geographyStagingDetail.setComment2(trimCommentTo512Char(value));
                        break;
                    case "comment3":
                        geographyStagingDetail.setComment3(trimCommentTo512Char(value));
                        break;
                    case "comment4":
                        geographyStagingDetail.setComment4(trimCommentTo512Char(value));
                        break;
                    case "comment5":
                        geographyStagingDetail.setComment5(trimCommentTo512Char(value));
                        break;
                }
            }
            if (GeographyActionType.ADD.equals(geographyStagingDetail.getGeographyActionType())) {
                geographyStagingDetail.setCreatedBy(loggedInUserName);
                geographyStagingDetail.setCreatedDate(new Date());

                switch (geographyType) {
                    case Subdivision:
                        if(!NumberUtils.isDigits(countryId)) {
                            Optional<Country> countryFromCode = masterService.getCountryByCode(countryId);
                            countryId = countryFromCode.map(Country::getId).orElse(null).toString();
                        }
                        break;

                    case Location:
                        if(!NumberUtils.isDigits(countryId)) {
                            Optional<Country> countryFromCode = masterService.getCountryByCode(countryId);
                            countryId = countryFromCode.map(Country::getId).orElse( null).toString();
                        }

                        if(!NumberUtils.isDigits(subdivisionId)) {
                            Optional<Subdivision> subdivisionFromCode = masterService.getSubdivisionByCode(subdivisionId);
                            subdivisionId = subdivisionFromCode.map(Subdivision::getId).orElse(null).toString();
                        }
                        break;

                    default:
                        break;
                }
            }
        }
        catch (Exception ex) {
            log.error(ex.getMessage(), ex);
        }
        geographyStagingDetail.setCountryId(convertToInteger(countryId));
        geographyStagingDetail.setSubdivisionId(convertToInteger(subdivisionId));
        geographyStagingDetail.setLocationId(convertToInteger(locationId));

        return geographyStagingDetail;
    }

    private String trimCommentTo512Char(String value) {
        return (value != null && value.length() > 512) ? value.substring(0, 512) : value;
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
            return value != null ? Date.from(DEFAULT_DATE_FORMATTER.parse(value).toInstant()) : null;
        } catch (ParseException e) {
            if (value != null) {
                try {
                    return Date.from(EXCEL_DATE_FORMATTER.parse(value).toInstant());
                } catch (ParseException ex) {}
            }
            return null;
        }
    }

    private List<GeographyIdentifier> getIdentifiers(String value) {
        if (!Strings.isNullOrEmpty(value)) {
            List<GeographyIdentifier> results = new ArrayList<>();
            String[] identifiers = value.split("\\|");
            for (String identifier : identifiers) {
                String[] typeAndValue = identifier.split("-");
                if (typeAndValue.length == 2) {
                    results.add(GeographyIdentifier.builder().type(typeAndValue[0].trim()).value(typeAndValue[1].trim()).build());
                } else if (typeAndValue.length == 1) {
                    results.add(GeographyIdentifier.builder().type(typeAndValue[0].trim()).value("").build());
                }
            }
            return results;
        }
        return null;
    }

    private List<FunctionCode> getFunctionCodes(String value) {
        List<FunctionCode> results = new ArrayList<>();
        if(!Strings.isNullOrEmpty(value)) {
            String[] functionCodes = value.split("\\|");
            for (String functionCode : functionCodes) {
                FunctionCode validFunctionCode = FunctionCode.fromFunctionCode(functionCode);
                if (validFunctionCode != null) {
                    results.add(validFunctionCode);
                }
            }
        }
        return results;
    }

}
