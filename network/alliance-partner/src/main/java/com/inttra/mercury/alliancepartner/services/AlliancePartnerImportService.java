package com.inttra.mercury.alliancepartner.services;

import com.github.jknack.handlebars.internal.lang3.StringUtils;
import com.google.inject.name.Named;
import com.inttra.mercury.alliancepartner.model.AlliancePartner;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerEntityType;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerImportFile;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerImportFileStatus;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerImportStatus;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerStagingDetail;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerStagingDetails;
import com.inttra.mercury.alliancepartner.persistance.AlliancePartnerDao;
import com.inttra.mercury.alliancepartner.persistance.AlliancePartnerImportFileDao;
import com.inttra.mercury.alliancepartner.persistance.AlliancePartnerStagingDetailDao;
import com.inttra.mercury.alliancepartner.util.AlliancePartnerImportResultUtil;
import com.inttra.mercury.alliancepartner.util.AlliancePartnerImportUtil;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cloudsdk.storage.api.StorageClient;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.provider.mercury.MercuryCompanyService;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.StreamingOutput;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.poi.util.TempFile;
import org.mybatis.guice.transactional.Transactional;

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

import static com.inttra.mercury.alliancepartner.model.AlliancePartnerImportConstants.ENTITY_PARTNER_MANAGEMENT_FILE_STORAGE;

@Singleton
@Slf4j
public class AlliancePartnerImportService {

    private static final String S3_FOLDER = "importFiles/alliancePartner";
    private static final int FILE_DOWNLOAD_EXPIRY_MINUTES = 60 * 3;

    private final AlliancePartnerImportFileDao importFileDao;
    private final AlliancePartnerStagingDetailDao stagingDetailDao;
    private final AlliancePartnerDao alliancePartnerDao;
    private final AlliancePartnerService alliancePartnerService;
    private final MercuryCompanyService mercuryCompanyService;
    private final AuditTrailService auditTrailService;
    private final StorageClient s3Client;
    private final String entityPartnerManagementFileStorage;

    @Inject
    public AlliancePartnerImportService(AlliancePartnerImportFileDao importFileDao,
            AlliancePartnerStagingDetailDao stagingDetailDao,
            AlliancePartnerDao alliancePartnerDao,
            AlliancePartnerService alliancePartnerService,
            MercuryCompanyService mercuryCompanyService,
            AuditTrailService auditTrailService,
            StorageClient s3Client,
            @Named(ENTITY_PARTNER_MANAGEMENT_FILE_STORAGE) String entityPartnerManagementFileStorage) {
        this.importFileDao = importFileDao;
        this.stagingDetailDao = stagingDetailDao;
        this.alliancePartnerDao = alliancePartnerDao;
        this.alliancePartnerService = alliancePartnerService;
        this.mercuryCompanyService = mercuryCompanyService;
        this.auditTrailService = auditTrailService;
        this.s3Client = s3Client;
        this.entityPartnerManagementFileStorage = entityPartnerManagementFileStorage;
    }

    public Integer uploadImportFile(InttraPrincipal loggedInUser,
            InputStream fileInputStream,
            String fileName,
            long fileSizeInBytes) throws Exception {

        AlliancePartnerImportFile importFile = AlliancePartnerImportFile.builder()
                .entityType(AlliancePartnerEntityType.AlliancePartner)
                .fileName(fileName)
                .fileDisplayName(fileName)
                .importUser(loggedInUser.calcFullName())
                .status(AlliancePartnerImportFileStatus.SUBMITTED)
                .build();

        importFile.validate(fileSizeInBytes);

        File tempFile = TempFile.createTempFile(UUID.randomUUID().toString(), ".xlsx");
        try {
            FileUtils.copyInputStreamToFile(fileInputStream, tempFile);
            if (!tempFile.exists() || tempFile.length() == 0) {
                throw new IllegalArgumentException("Uploaded file is empty or could not be written to disk");
            }

            String s3Path = uploadToS3(tempFile, fileName, entityPartnerManagementFileStorage);
            importFile.setFileS3Path(s3Path);
            importFileDao.insertImportFile(importFile);

            final Integer fileId = importFile.getFileId();
            final File fileForAsync = tempFile;
            CompletableFuture.runAsync(() -> processImportFile(loggedInUser, fileId, fileName, s3Path, fileForAsync));

            return fileId;
        } catch (Exception exception) {
            log.error("Error during Alliance Partner import upload", exception);
            if (importFile.getFileId() != null) {
                importFileDao.updateImportFileStatus(importFile.getFileId(), AlliancePartnerImportFileStatus.FAILED);
            }
            throw exception;
        }
    }

    public void processImportFile(InttraPrincipal loggedInUser,
            Integer fileId,
            String fileName,
            String s3Path,
            File file) {
        importFileDao.updateImportFileStatus(fileId, AlliancePartnerImportFileStatus.PROCESSING);
        try {
            List<AlliancePartner> alliancePartners = AlliancePartnerImportUtil.parseWorkbook(file);

            int rowCounter = 1;
            for (AlliancePartner alliancePartner : alliancePartners) {
                String apRowId = String.format("AP-%03d", rowCounter++);
                processAlliancePartner(loggedInUser, fileId, fileName, s3Path, apRowId, alliancePartner);
            }

            boolean anyFailures = stagingDetailDao.hasAnyFailures(fileId, AlliancePartnerEntityType.AlliancePartner);
            AlliancePartnerImportFileStatus finalStatus = anyFailures
                    ? AlliancePartnerImportFileStatus.COMPLETED_WITH_FAILURES
                    : AlliancePartnerImportFileStatus.COMPLETED;
            importFileDao.updateImportFileStatus(fileId, finalStatus);
        } catch (Exception exception) {
            log.error("Fatal error processing Alliance Partner import fileId={}", fileId, exception);
            importFileDao.updateImportFileStatus(fileId, AlliancePartnerImportFileStatus.FAILED);
        }
    }

    public void processAlliancePartner(InttraPrincipal loggedInUser,
            Integer fileId,
            String fileName,
            String s3Path,
            String apRowId,
            AlliancePartner alliancePartner) {
        Date now = new Date();
        AlliancePartnerStagingDetail stagingDetail = AlliancePartnerStagingDetail.builder()
                .fileId(fileId)
                .entityType(AlliancePartnerEntityType.AlliancePartner)
            .apRowId(apRowId)
                .alliancePartner(alliancePartner)
                .importStatus(AlliancePartnerImportStatus.STAGED)
                .fileName(fileName)
                .importFileLocation(s3Path)
                .createdBy(loggedInUser.calcFullName())
                .createdDate(now)
                .lastModifiedBy(loggedInUser.calcFullName())
                .lastModifiedDate(now)
                .build();

        stagingDetailDao.insertStagingDetail(stagingDetail);

        try {
            normalizeAndValidateForImport(alliancePartner);
            AlliancePartner saved = applyBulkImportAlliancePartner(alliancePartner, loggedInUser);
            stagingDetail.setCommercialEntityId(saved.getId());
            stagingDetail.setImportStatus(AlliancePartnerImportStatus.SUCCESS);
        } catch (Exception exception) {
            stagingDetail.setImportStatus(AlliancePartnerImportStatus.FAILED);
            stagingDetail.setImportStatusReason(exception.getMessage());
        }

        stagingDetail.setLastModifiedDate(new Date());
        stagingDetailDao.updateStagingDetail(stagingDetail);
    }

    public void normalizeAndValidateForImport(AlliancePartner alliancePartner) {
        if (alliancePartner == null) {
            throw new IllegalArgumentException("Alliance Partner cannot be null");
        }
        if (alliancePartner.getNetworkParticipant() == null
                || alliancePartner.getNetworkParticipant().getInttraCompanyId() == null
                || alliancePartner.getNetworkParticipant().getInttraCompanyId() <= 0) {
            throw new IllegalArgumentException("partnerInttraCompanyId is required");
        }
        if (alliancePartner.getAlliancePartnerType() == null || alliancePartner.getAlliancePartnerType().isBlank()) {
            throw new IllegalArgumentException("partnerType is required");
        }

        if (!com.inttra.mercury.alliancepartner.model.AlliancePartnerType
                .isValid(alliancePartner.getAlliancePartnerType())) {
            throw new IllegalArgumentException("Invalid partnerType: " + alliancePartner.getAlliancePartnerType());
        }
        alliancePartner.setAlliancePartnerType(
                com.inttra.mercury.alliancepartner.model.AlliancePartnerType
                        .normalize(alliancePartner.getAlliancePartnerType()));

        NetworkParticipant partnerNetworkParticipant = mercuryCompanyService.getNetworkParticipantByInttraCompanyId(
                String.valueOf(alliancePartner.getNetworkParticipant().getInttraCompanyId()));
        if (partnerNetworkParticipant == null) {
            throw new IllegalArgumentException("Invalid partnerInttraCompanyId: "
                    + alliancePartner.getNetworkParticipant().getInttraCompanyId());
        }
        if (!"ACTIVE".equalsIgnoreCase(partnerNetworkParticipant.getStatus())) {
            throw new IllegalArgumentException(
                    "Partner company is not active: " + partnerNetworkParticipant.getInttraCompanyId());
        }
        alliancePartner.setNetworkParticipant(partnerNetworkParticipant);

        if (alliancePartner.getId() != null) {
            // Update Alliance partner Validations
            AlliancePartner existingAlliancePartner = alliancePartnerDao.getAlliancePartner(alliancePartner.getId());
            if (existingAlliancePartner == null) {
                throw new IllegalArgumentException(
                        "No existing Alliance Partner found with ID: " + alliancePartner.getId());
            } else {
                if (partnerNetworkParticipant.getId() != existingAlliancePartner.getNetworkParticipant().getId()) {
                    throw new IllegalArgumentException(
                            "partnerInttraCompanyId does not match existing record for alliance partner ID: "
                                    + alliancePartner.getId());
                }
                AlliancePartner duplicateAlliancePartner = alliancePartnerDao
                        .findAlliancePartnerByNetworkParticipantIdAndType(
                                partnerNetworkParticipant.getId(), alliancePartner.getAlliancePartnerType());
                if (duplicateAlliancePartner != null
                        && !duplicateAlliancePartner.getId().equals(alliancePartner.getId())) {
                    throw new IllegalArgumentException(
                            "An Alliance Partner with the same partnerInttraCompanyId and partnerType already exists.");
                }
            }

        } else {
            // Create new Alliance Partner Validations
            AlliancePartner existingAlliancePartner = alliancePartnerDao
                    .findAlliancePartnerByNetworkParticipantIdAndType(
                            partnerNetworkParticipant.getId(), alliancePartner.getAlliancePartnerType());
            if (existingAlliancePartner != null) {
                throw new IllegalArgumentException(
                        "An Alliance Partner with the same partnerInttraCompanyId and partnerType already exists.");
            }
        }

        List<NetworkParticipant> associatedCompanies = new ArrayList<>();
        if (alliancePartner.getAssociatedNetworkParticipants() != null) {
            for (NetworkParticipant associated : alliancePartner.getAssociatedNetworkParticipants()) {
                if (associated.getInttraCompanyId() == null || associated.getInttraCompanyId() <= 0) {
                    throw new IllegalArgumentException("associatedCompanyId is required for associated rows");
                }
                NetworkParticipant resolvedAssociatedNetworkParticipant = mercuryCompanyService.getNetworkParticipantByInttraCompanyId(
                        String.valueOf(associated.getInttraCompanyId()));
                if (resolvedAssociatedNetworkParticipant == null) {
                    throw new IllegalArgumentException(
                            "Invalid associatedCompanyId: " + associated.getInttraCompanyId());
                }
                if (!"ACTIVE".equalsIgnoreCase(resolvedAssociatedNetworkParticipant.getStatus())) {
                    throw new IllegalArgumentException(
                            "Associated company is not active: " + resolvedAssociatedNetworkParticipant.getInttraCompanyId());
                }
                if (resolvedAssociatedNetworkParticipant.getId() == (partnerNetworkParticipant.getId())) {
                    throw new IllegalArgumentException("Associated company cannot be same as partner company");
                }
                associatedCompanies.add(resolvedAssociatedNetworkParticipant);
            }
        }
        alliancePartner.setAssociatedNetworkParticipants(uniqueById(associatedCompanies));

    }

    @Transactional
    public AlliancePartner applyBulkImportAlliancePartner(AlliancePartner alliancePartner,
            InttraPrincipal loggedInUser) {
        boolean isNew = alliancePartner.getId() == null;
        AlliancePartner previousObject = isNew ? null : alliancePartnerDao.getAlliancePartner(alliancePartner.getId());
        if (isNew) {
            AlliancePartner createdAlliancePartner = alliancePartnerService.createAlliancePartner(alliancePartner,
                    loggedInUser);
            alliancePartner.setId(createdAlliancePartner.getId());
            previousObject = createdAlliancePartner;
        } else {
            if (previousObject != null && !previousObject.getAlliancePartnerType()
                    .equalsIgnoreCase(alliancePartner.getAlliancePartnerType())) {
                // edit only if there is a partnerType change
                alliancePartner = alliancePartnerDao.editAlliancePartner(alliancePartner.getId(), alliancePartner,
                        loggedInUser.calcFullName());
            }
        }

        if (!isNew) {
            alliancePartnerDao.demapAllPartnersByAlliancePartnerId(alliancePartner.getId());
        }
        if (alliancePartner.getAssociatedNetworkParticipants() != null
                && !alliancePartner.getAssociatedNetworkParticipants().isEmpty()) {
            alliancePartnerDao.mapPartners(alliancePartner.getId(), alliancePartner, loggedInUser.calcFullName());
        }

        AlliancePartner bulkUpdatedPartner = alliancePartnerDao.getAlliancePartner(alliancePartner.getId());
        if (previousObject != null) {
            auditTrailService.addAuditTrails(previousObject.getAuditTrailsOnUpdate(loggedInUser, bulkUpdatedPartner));

        }
        return bulkUpdatedPartner;

    }

    public List<AlliancePartnerImportFile> getImportFiles(int batchSize, int offset) {
        return importFileDao.getAllImportFiles(AlliancePartnerEntityType.AlliancePartner, batchSize, offset);
    }

    public int getImportFilesTotalCount() {
        return importFileDao.getImportFilesTotalCount(AlliancePartnerEntityType.AlliancePartner);
    }

    public AlliancePartnerStagingDetails getStagingDetails(Integer fileId,
            AlliancePartnerImportStatus importStatus,
            int batchSize,
            int offset) {
        return stagingDetailDao.getStagingDetails(fileId,
                AlliancePartnerEntityType.AlliancePartner,
                importStatus,
                batchSize,
                offset);
    }

    public StreamingOutput getResultExcel(Integer fileId) {
        Optional<AlliancePartnerImportFile> importFile = importFileDao.getImportFileById(fileId);
        if (importFile.isEmpty()) {
            throw new NotFoundException("No import file found for fileId: " + fileId);
        }
        List<AlliancePartnerStagingDetail> stagingDetails = stagingDetailDao.getAllStagingDetails(fileId,
                AlliancePartnerEntityType.AlliancePartner);
        return AlliancePartnerImportResultUtil.buildResultWorkbook(stagingDetails);
    }

    public String getImportFilePresignedUrl(Integer fileId) {
        Optional<AlliancePartnerImportFile> importFile = importFileDao.getImportFileById(fileId);
        if (importFile.isEmpty()) {
            throw new NotFoundException("No import file found for fileId: " + fileId);
        }
        try {
            return s3Client.generatePresignedUrl(
                    entityPartnerManagementFileStorage,
                    importFile.get().getFileS3Path(),
                    Duration.ofMinutes(FILE_DOWNLOAD_EXPIRY_MINUTES),
                    null);
        } catch (Exception exception) {
            log.error("Error generating presigned URL for fileId={}", fileId, exception);
            throw new RuntimeException("Could not generate presigned URL", exception);
        }
    }

    private List<NetworkParticipant> uniqueById(List<NetworkParticipant> participants) {
        Map<Integer, NetworkParticipant> unique = new LinkedHashMap<>();
        for (NetworkParticipant participant : participants) {
            if (participant != null && participant.getId() >= 0 && !unique.containsKey(participant.getId())) {
                unique.put(participant.getId(), participant);
            }
        }
        return new ArrayList<>(unique.values());
    }

    private String uploadToS3(File file, String fileName, String bucketName) {
        String s3Path = S3_FOLDER + "/" + fileName;

        if (file == null || !file.exists() || !file.isFile()) {
            throw new IllegalArgumentException("Upload file is missing or invalid: " + fileName);
        }
        if (file.length() <= 0) {
            throw new IllegalArgumentException("Upload file is empty: " + fileName);
        }

        try {
            s3Client.putObject(bucketName, s3Path, file);
            return s3Path;
        } catch (Exception exception) {
            throw new RuntimeException("Failed to upload file to S3: " + fileName, exception);
        }
    }
}
