package com.inttra.mercury.manage.geography.services;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.excel.impl.ExcelRow;
import com.inttra.mercury.manage.geography.model.GeographyFileDetails;
import com.inttra.mercury.manage.geography.model.GeographyFileStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.GeographyType;
import com.inttra.mercury.manage.geography.persistence.GeographyFileDetailsDao;
import com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailDao;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.util.Optional;
import java.util.function.Consumer;


@Slf4j
public class GeographyFileProcessService {

    private final GeographyFileDetailsDao geographyFileDetailsDao;
    private final GeographyStagingDetailDao geographyStagingDetailDao;
    private final ImportValidationService validatorService;
    private final GeographyMasterService importerService;

    private boolean allFileRecordSuccess;

    @Inject
    GeographyFileProcessService(GeographyFileDetailsDao geographyFileDetailsDao,
                                GeographyStagingDetailDao geographyStagingDetailDao,
                                ImportValidationService validatorService,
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
        // CompletableFuture.runAsync(() -> initiateProcessImports(loggedInUser, fileDetails, file));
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
         *      --> if allFileRecordSuccess = true --> set fileDetails status COMPLETED_WITH_FAILURES
         *      --> update fileDetails
         * 6. if any error catch
         *      --> update file detail status as FAILED
         * */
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
        return null;
    }


    /**
     * save GeographyStagingDetail
     *
     * @param geographyStagingDetail
     * @return GeographyStagingDetail
     * */
    private GeographyStagingDetail saveGeographyStagingDetail(GeographyStagingDetail geographyStagingDetail) {
        /*
        * 1. insert geographyStagingDetail
        *       --> geographyStagingDetailDao.insertGeographyStagingDetail(geographyStagingDetail);
        * 2. get geographyStagingDetail by param
        *       --> geographyStagingDetailDao.get(geographyStagingDetail);
        * */
        return null;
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
        return null;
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
    }

}
