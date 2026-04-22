package com.inttra.mercury.commercialentity.services;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cloudsdk.storage.api.StorageClient;
import com.inttra.mercury.commercialentity.model.CommercialEntity;
import com.inttra.mercury.commercialentity.model.CommercialEntityContract;
import com.inttra.mercury.commercialentity.model.CommercialEntityFileStatus;
import com.inttra.mercury.commercialentity.model.CommercialEntityImportFile;
import com.inttra.mercury.commercialentity.model.CommercialEntityImportStatus;
import com.inttra.mercury.commercialentity.model.CommercialEntityStagingDetail;
import com.inttra.mercury.commercialentity.model.CommercialEntityStagingDetails;
import com.inttra.mercury.commercialentity.model.EntityPartnerType;
import com.inttra.mercury.commercialentity.persistance.CommercialEntityDao;
import com.inttra.mercury.commercialentity.persistance.CommercialEntityImportFileDao;
import com.inttra.mercury.commercialentity.persistance.CommercialEntityStagingDetailDao;
import com.inttra.mercury.commercialentity.util.CommercialEntityImportUtil;
import com.inttra.mercury.commercialentity.util.CommercialEntityImportResultUtil;
import com.inttra.mercury.commercialentity.util.CommercialEntityValidationHelper;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.provider.mercury.MercuryCompanyService;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.hc.core5.annotation.Contract;
import org.apache.poi.util.TempFile;
import org.mybatis.guice.transactional.Transactional;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import com.google.inject.name.Named;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.StreamingOutput;
import java.io.File;
import java.io.InputStream;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.inttra.mercury.commercialentity.model.Constants.ENTITY_PARTNER_MANAGEMENT_FILE_STORAGE;

@Singleton
@Slf4j
public class CommercialEntityImportService {

    public static final String CE_IMPORT_S3_BUCKET = "ceImportS3BucketName";
    private static final String S3_FOLDER = "importFiles/commercialEntity";
    private static final int FILE_DOWNLOAD_EXPIRY_MINUTES = 60 * 3; // 3 hours

    private final CommercialEntityImportFileDao importFileDao;
    private final CommercialEntityStagingDetailDao stagingDetailDao;
    private final CommercialEntityService commercialEntityService;
    private final CommercialEntityValidationHelper commercialEntityValidationHelper;
    private final CommercialEntityDao commercialEntityDao;
    private final StorageClient s3Client;
    private final String entityPartnerManagementFileStorage;
    private final MercuryCompanyService mercuryCompanyService;

    @Inject
    public CommercialEntityImportService(CommercialEntityImportFileDao importFileDao,
            CommercialEntityStagingDetailDao stagingDetailDao,
            CommercialEntityService commercialEntityService,
            CommercialEntityValidationHelper commercialEntityValidationHelper,
            StorageClient s3Client,
            @Named(ENTITY_PARTNER_MANAGEMENT_FILE_STORAGE) String entityPartnerManagementFileStorage,
            CommercialEntityDao commercialEntityDao, MercuryCompanyService mercuryCompanyService) {
        this.importFileDao = importFileDao;
        this.stagingDetailDao = stagingDetailDao;
        this.commercialEntityService = commercialEntityService;
        this.commercialEntityValidationHelper = commercialEntityValidationHelper;
        this.s3Client = s3Client;
        this.entityPartnerManagementFileStorage = entityPartnerManagementFileStorage;
        this.commercialEntityDao = commercialEntityDao;
        this.mercuryCompanyService = mercuryCompanyService;
    }

    // -------------------------------------------------------------------------
    // Upload: validate → temp file → S3 → DB file record → async process
    // -------------------------------------------------------------------------

    /**
     * Entry point called from the resource layer.
     * Returns the generated fileId so the caller can poll status.
     */
    public Integer uploadImportFile(InttraPrincipal loggedInUser,
            InputStream fileInputStream,
            String fileName,
            long fileSizeInBytes) throws Exception {

        CommercialEntityImportFile importFile = CommercialEntityImportFile.builder()
                .entityType(EntityPartnerType.CommercialEntity)
                .fileName(fileName)
                .fileDisplayName(fileName)
                .importUser(loggedInUser.calcFullName())
                .status(CommercialEntityFileStatus.SUBMITTED)
                .build();

        // Validate size and extension
        importFile.validate(fileSizeInBytes);

        // Write stream to temp file so we can upload to S3 and re-read for processing
        File tempFile = TempFile.createTempFile(UUID.randomUUID().toString(), ".xlsx");
        try {
            FileUtils.copyInputStreamToFile(fileInputStream, tempFile);
            if (!tempFile.exists() || tempFile.length() == 0) {
                throw new IllegalArgumentException("Uploaded file is empty or could not be written to disk");
            }

            // Upload to S3
            String s3Path = uploadToS3(tempFile, fileName, entityPartnerManagementFileStorage);
            importFile.setFileS3Path(s3Path);

            // Persist file record
            importFileDao.insertImportFile(importFile);
            log.info("CE import file saved: fileId={} fileName={}", importFile.getFileId(), fileName);

            // Kick off async processing
            final Integer fileId = importFile.getFileId();
            final File fileForAsync = tempFile;
            CompletableFuture.runAsync(() -> processImportFile(loggedInUser, fileId, fileName, s3Path, fileForAsync));

            return fileId;

        } catch (Exception e) {
            log.error("Error during CE import upload: {}", e.getMessage(), e);
            if (importFile.getFileId() != null) {
                importFileDao.updateImportFileStatus(importFile.getFileId(), CommercialEntityFileStatus.FAILED);
            }
            throw e;
        }
    }

    // -------------------------------------------------------------------------
    // Async processing: parse → stage → validate & apply → update statuses
    // -------------------------------------------------------------------------

    public void processImportFile(InttraPrincipal loggedInUser,
            Integer fileId,
            String fileName,
            String s3Path,
            File file) {
        importFileDao.updateImportFileStatus(fileId, CommercialEntityFileStatus.PROCESSING);
        try {
            List<CommercialEntity> entities = CommercialEntityImportUtil.parseWorkbook(file);
            log.info("Parsed {} CE groups from file fileId={}", entities.size(), fileId);

            int ceCounter = 1;
            for (CommercialEntity entity : entities) {
                String ceRowId = String.format("CE-%03d", ceCounter++);
                processEntity(loggedInUser, fileId, fileName, s3Path, ceRowId, entity);
            }

            boolean anyFailures = stagingDetailDao.hasAnyFailures(fileId, EntityPartnerType.CommercialEntity);
            CommercialEntityFileStatus finalStatus = anyFailures
                    ? CommercialEntityFileStatus.COMPLETED_WITH_FAILURES
                    : CommercialEntityFileStatus.COMPLETED;
            importFileDao.updateImportFileStatus(fileId, finalStatus);
            log.info("CE import fileId={} finished with status={}", fileId, finalStatus);

        } catch (Exception e) {
            log.error("Fatal error processing CE import fileId={}: {}", fileId, e.getMessage(), e);
            importFileDao.updateImportFileStatus(fileId, CommercialEntityFileStatus.FAILED);
        }
    }

    public void processEntity(InttraPrincipal loggedInUser,
            Integer fileId,
            String fileName,
            String s3Path,
            String ceRowId,
            CommercialEntity entity) {
        Date now = new Date();
        CommercialEntityStagingDetail stagingDetail = CommercialEntityStagingDetail.builder()
                .fileId(fileId)
                .entityType(EntityPartnerType.CommercialEntity)
                .ceRowId(ceRowId)
                .commercialEntity(entity)
                .importStatus(CommercialEntityImportStatus.STAGED)
                .fileName(fileName)
                .importFileLocation(s3Path)
                .createdBy(loggedInUser.calcFullName())
                .createdDate(now)
                .lastModifiedBy(loggedInUser.calcFullName())
                .lastModifiedDate(now)
                .build();

        stagingDetailDao.insertStagingDetail(stagingDetail);

        try {

            validateBulkImportCommercialEntity(entity);
            CommercialEntity saved = applyBulkImportCommercialEntity(entity, loggedInUser);
            stagingDetail.setCommercialEntityId(saved.getId());
            stagingDetail.setImportStatus(CommercialEntityImportStatus.SUCCESS);
            log.info("CE {} applied successfully: entityId={}", ceRowId, saved.getId());
        } catch (Exception e) {
            log.warn("CE {} failed: {}", ceRowId, e.getMessage());
            stagingDetail.setImportStatus(CommercialEntityImportStatus.FAILED);
            stagingDetail.setImportStatusReason(e.getMessage());
        }

        stagingDetail.setLastModifiedDate(new Date());
        stagingDetailDao.updateStagingDetail(stagingDetail);
    }

    public List<NetworkParticipant> getUniqueNetworkParticipantsByInttraCompanyId(
            List<NetworkParticipant> networkParticipants) {
        Map<Integer, NetworkParticipant> uniqueByCompanyId = new LinkedHashMap<>();
        for (NetworkParticipant participant : networkParticipants) {
            if (!uniqueByCompanyId.containsKey(participant.getInttraCompanyId())) {
                uniqueByCompanyId.put(participant.getInttraCompanyId(), participant);
            }
        }
        return new ArrayList<>(uniqueByCompanyId.values());
    }

    /**
     * Validates the commercial entity for bulk import.
     */
    public void validateBulkImportCommercialEntity(CommercialEntity entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Commercial entity cannot be null");
        }

        if (entity.getId() == null) {
            // New CommercialEntity - validate that child IDs are not set (they must be
            // generated on create)
            validateCreateChildIds(entity);
        }

        commercialEntityValidationHelper.validateCommercialEntity(entity);
        if (entity.getContracts() != null) {
            for (CommercialEntityContract contract : entity.getContracts()) {
                commercialEntityValidationHelper.validateContract(contract);
            }
        }

        if (entity.getNetworkParticipants() != null && !entity.getNetworkParticipants().isEmpty()) {
            getUniqueNetworkParticipantsByInttraCompanyId(entity.getNetworkParticipants());

            validateNetworkParticipantsByInttraCompanyId(entity.getNetworkParticipants());

        }

        if (entity.getId() != null && entity.getId() > 0) {
            // For updates, also validate that the entity exists
            CommercialEntity existingCommercialEntity = commercialEntityDao.getCommercialEntity(entity.getId());
            if (existingCommercialEntity == null) {
                throw new NotFoundException("No existing Commercial Entity found with ID: " + entity.getId());
            }

            // Existing commercial entity - validate if contract /addresses/contacts with
            // IDs actually belong to the entity being updated
            if (entity.getAddresses() != null) {
                entity.getAddresses().stream()
                        .filter(address -> address.getId() != null)
                        .forEach(address -> {
                            boolean match = existingCommercialEntity.getAddresses().stream()
                                    .anyMatch(existingAddress -> existingAddress.getId().equals(address.getId()));
                            if (!match) {
                                throw new IllegalArgumentException("Address ID " + address.getId()
                                        + " does not belong to Commercial Entity ID " + entity.getId());
                            }
                        });
            }

            if (entity.getContacts() != null) {
                entity.getContacts().stream()
                        .filter(contact -> contact.getId() != null)
                        .forEach(contact -> {
                            boolean match = existingCommercialEntity.getContacts().stream()
                                    .anyMatch(existingContact -> existingContact.getId().equals(contact.getId()));
                            if (!match) {
                                throw new IllegalArgumentException("Contact ID " + contact.getId()
                                        + " does not belong to Commercial Entity ID " + entity.getId());
                            }
                        });
            }

            if (entity.getContracts() != null) {
                entity.getContracts().stream()
                        .filter(contract -> contract.getId() != null)
                        .forEach(contract -> {
                            boolean match = existingCommercialEntity.getContracts().stream()
                                    .anyMatch(existingContract -> existingContract.getId().equals(contract.getId()));
                            if (!match) {
                                throw new IllegalArgumentException("Contract ID " + contract.getId()
                                        + " does not belong to Commercial Entity ID " + entity.getId());
                            }
                        });
            }

            if (entity.getNetworkParticipants() != null && !entity.getNetworkParticipants().isEmpty()) {
                
                for (NetworkParticipant participant : entity.getNetworkParticipants()) {
                    List<Integer> mappedCommercialEntityIds = commercialEntityDao
                            .getMappedCommercialEntityIdsByNetworkParticipantId(participant.getId());
                    if (mappedCommercialEntityIds != null && !mappedCommercialEntityIds.isEmpty()) {
                        boolean isMappedToAnotherEntity = mappedCommercialEntityIds.stream()
                                .anyMatch(mappedId -> !mappedId.equals(entity.getId()));
                        if (isMappedToAnotherEntity) {
                            throw new IllegalArgumentException("Inttra Company  " + participant.getInttraCompanyId()
                                    + " is already mapped to another Commercial Entity");
                        }
                    }

                }
            }

        }
    }

    public void validateNetworkParticipantsByInttraCompanyId(List<NetworkParticipant> networkParticipants) {

        for (NetworkParticipant participant : networkParticipants) {
            if (participant.getInttraCompanyId() == null) {
                throw new IllegalArgumentException(
                        "Network participant Inttra Company ID cannot be null: " + participant.getId());

            }
            NetworkParticipant networkParticipant = mercuryCompanyService
                    .getNetworkParticipantByInttraCompanyId(String.valueOf(participant.getInttraCompanyId()));
            if (networkParticipant == null) {
                throw new IllegalArgumentException("Invalid network participant: " + participant.getId());
            }
            if (!"ACTIVE".equalsIgnoreCase(networkParticipant.getStatus())) {
                throw new IllegalArgumentException("Network participant is not active: " + participant.getId());

            }

            participant.setName(networkParticipant.getName());
            participant.setInttraCompanyId(networkParticipant.getInttraCompanyId());
            participant.setId(networkParticipant.getId());

        }
    }

    public void validateCreateChildIds(CommercialEntity entity) {
        List<String> invalidChildTypes = new ArrayList<>();

        if (entity.getAddresses() != null
                && entity.getAddresses().stream().anyMatch(address -> address != null && address.getId() != null)) {
            invalidChildTypes.add("Address");
        }

        if (entity.getContacts() != null
                && entity.getContacts().stream().anyMatch(contact -> contact != null && contact.getId() != null)) {
            invalidChildTypes.add("Contact");
        }

        if (entity.getContracts() != null
                && entity.getContracts().stream().anyMatch(contract -> contract != null && contract.getId() != null)) {
            invalidChildTypes.add("Contract");
        }

        if (!invalidChildTypes.isEmpty()) {
            throw new IllegalArgumentException(
                    "CommercialEntity ID is null, so child IDs must also be null for: "
                            + String.join(", ", invalidChildTypes)
                            + ". NetworkParticipant ID is allowed.");
        }
    }

    @Transactional
    public CommercialEntity applyBulkImportCommercialEntity(CommercialEntity entity, InttraPrincipal loggedInUser) {
        if (entity.getId() != null) {
            // Update path: ID present on the CommercialEntity row
            commercialEntityService.editCommercialEntity(entity.getId(), entity, loggedInUser);

            if (entity.getContracts() != null && !entity.getContracts().isEmpty()) {
                for (CommercialEntityContract contract : entity.getContracts()) {
                    if (contract.getId() != null) {
                        commercialEntityService.updateCommercialEntityContract(contract, loggedInUser);
                    } else {
                        commercialEntityService.createCommercialEntityContract(contract, loggedInUser);
                    }

                }
            }

        } else {
            commercialEntityService.createCommercialEntity(entity, loggedInUser);
            if (entity.getContracts() != null && !entity.getContracts().isEmpty()) {
                for (CommercialEntityContract contract : entity.getContracts()) {
                    commercialEntityService.createCommercialEntityContract(contract, loggedInUser);
                }
            }
        }

        bulkMapCommercialEntityContracts(entity, loggedInUser);
        bulkMapCommercialEntityNetworkParticipants(entity, loggedInUser);
        return commercialEntityDao.getCommercialEntity(entity.getId());
    }

    public void bulkMapCommercialEntityNetworkParticipants(CommercialEntity entity, InttraPrincipal loggedInUser) {

        if (entity.getNetworkParticipants() != null && !entity.getNetworkParticipants().isEmpty()) {
            for (NetworkParticipant participant : entity.getNetworkParticipants()) {
                if (participant.getId() <= 0) {
                    throw new IllegalArgumentException("Network Participant ID should be present for mapping");
                }

              List<Integer> mappedCommercialEntityIds = commercialEntityDao.getMappedCommercialEntityIdsByNetworkParticipantId(participant.getId());
                if (mappedCommercialEntityIds != null && !mappedCommercialEntityIds.isEmpty()) {
                    boolean isMappedToAnotherEntity = mappedCommercialEntityIds.stream()
                            .anyMatch(mappedId -> !mappedId.equals(entity.getId()));
                    if (isMappedToAnotherEntity) {
                        throw new IllegalArgumentException("Inttra Company  " + participant.getInttraCompanyId()
                                + " is already mapped to another Commercial Entity");
                    }
                }
            }
            commercialEntityDao.deleteCommercialEntityParticipantMapByCommercialEntityId(entity.getId());
            if (entity.getNetworkParticipants() != null && !entity.getNetworkParticipants().isEmpty()) {
                commercialEntityDao.mapCompanies(entity.getId(), entity, loggedInUser.calcFullName());
            }

        }
    }

    public void bulkMapCommercialEntityContracts(CommercialEntity entity, InttraPrincipal loggedInUser) {
        if (entity.getContracts() != null && !entity.getContracts().isEmpty()) {
            for (CommercialEntityContract contract : entity.getContracts()) {
                if (contract.getId() == null) {
                    throw new IllegalArgumentException("Contract ID cannot be null for mapping");
                }
            }
        }
        commercialEntityDao.deleteCommercialEntityContractMapByCommercialEntityId(entity.getId());
        if (entity.getContracts() != null && !entity.getContracts().isEmpty()) {
            commercialEntityDao.mapContracts(entity.getId(), entity, loggedInUser.calcFullName());

        }
    }

    // -------------------------------------------------------------------------
    // Result Excel: build workbook from staging rows with Status + Message cols
    // -------------------------------------------------------------------------

    public StreamingOutput getResultExcel(Integer fileId) {
        Optional<CommercialEntityImportFile> importFile = importFileDao.getImportFileById(fileId);
        if (importFile.isEmpty()) {
            throw new NotFoundException("No import file found for fileId: " + fileId);
        }
        List<CommercialEntityStagingDetail> stagingDetails = stagingDetailDao.getAllStagingDetails(fileId,
                EntityPartnerType.CommercialEntity);
        return CommercialEntityImportResultUtil.buildResultWorkbook(stagingDetails);
    }

    // -------------------------------------------------------------------------
    // File listing
    // -------------------------------------------------------------------------

    public List<CommercialEntityImportFile> getImportFiles(int batchSize, int offset) {
        return importFileDao.getAllImportFiles(EntityPartnerType.CommercialEntity, batchSize, offset);
    }

    public int getImportFilesTotalCount() {
        return importFileDao.getImportFilesTotalCount(EntityPartnerType.CommercialEntity);
    }

    public CommercialEntityStagingDetails getStagingDetails(Integer fileId,
            CommercialEntityImportStatus importStatus,
            int batchSize,
            int offset) {
        return stagingDetailDao.getStagingDetails(fileId, EntityPartnerType.CommercialEntity,
                importStatus, batchSize, offset);
    }

    // -------------------------------------------------------------------------
    // Presigned URL for original uploaded file
    // -------------------------------------------------------------------------

    public String getImportFilePresignedUrl(Integer fileId) {
        Optional<CommercialEntityImportFile> importFile = importFileDao.getImportFileById(fileId);
        if (importFile.isEmpty()) {
            throw new NotFoundException("No import file found for fileId: " + fileId);
        }
        try {
            return s3Client.generatePresignedUrl(
                    entityPartnerManagementFileStorage,
                    importFile.get().getFileS3Path(),
                    Duration.ofMinutes(FILE_DOWNLOAD_EXPIRY_MINUTES),
                    null);
        } catch (Exception e) {
            log.error("Error generating presigned URL for fileId={}", fileId, e);
            throw new RuntimeException("Could not generate presigned URL", e);
        }
    }

    // -------------------------------------------------------------------------
    // S3 upload helper
    // -------------------------------------------------------------------------

    private String uploadToS3(File file, String fileName, String bucketName) {
        String s3Path = S3_FOLDER + "/" + fileName;
        log.info("Preparing CE import upload: fileName={} bucket={} key={}", fileName, bucketName, s3Path);
        if (file == null || !file.exists() || !file.isFile()) {
            throw new IllegalArgumentException("Upload file is missing or invalid: " + fileName);
        }
        log.info("CE import temp file details: absolutePath={} sizeBytes={}", file.getAbsolutePath(), file.length());
        if (file.length() <= 0) {
            throw new IllegalArgumentException("Upload file is empty: " + fileName);
        }

        try {
            s3Client.putObject(bucketName, s3Path, file);
            log.info("Uploaded CE import file to S3: {}", s3Path);
            return s3Path;
        } catch (Exception e) {
            log.error("S3 upload failed for file: {}", fileName, e);
            throw new RuntimeException("Failed to upload file to S3: " + fileName, e);
        }
    }
}
