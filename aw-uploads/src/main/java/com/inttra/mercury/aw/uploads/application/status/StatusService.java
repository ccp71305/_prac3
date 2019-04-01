package com.inttra.mercury.aw.uploads.application.status;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.aw.uploads.domain.FailedStatusSpecification;
import com.inttra.mercury.aw.uploads.domain.NeedsUpdateSpecification;
import com.inttra.mercury.aw.uploads.domain.UploadStatus;
import com.inttra.mercury.aw.uploads.domain.UploadStatusFactory;
import com.inttra.mercury.aw.uploads.infrastructure.persistence.UploadStatusRepository;
import com.inttra.mercury.aw.uploads.infrastructure.reactor.Reactor;
import com.inttra.mercury.aw.uploads.infrastructure.tenancy.TenantContext;

import java.util.Optional;

@Singleton
public final class StatusService {
    private static final NeedsUpdateSpecification needsUpdateSpecification = new NeedsUpdateSpecification();
    private static final FailedStatusSpecification failedSpecification = new FailedStatusSpecification();

    private final UploadStatusRepository uploadStatusRepository;
    private final UploadStatusFactory uploadStatusFactory;
    private final Reactor<UpdateStatusCommand> reactor;
    private final TxErrorCollector txErrorCollector;

    @Inject
    public StatusService(UploadStatusRepository uploadStatusRepository,
                         UploadStatusFactory uploadStatusFactory,
                         Reactor<UpdateStatusCommand> reactor,
                         TxErrorCollector txErrorCollector) {
        this.uploadStatusRepository = uploadStatusRepository;
        this.uploadStatusFactory = uploadStatusFactory;
        this.reactor = reactor;
        this.txErrorCollector = txErrorCollector;
    }

    public void initTracking(InitTrackingCommand initTrackingCommand, TenantContext tenantContext) {
        UploadStatus uploadStatus = uploadStatusFactory.createForNewUpload(
                initTrackingCommand.getUploadTrackingId(),
                initTrackingCommand.getFileName(),
                initTrackingCommand.getApplication(),
                initTrackingCommand.getType(),
                tenantContext
        );
        uploadStatusRepository.saveIfNotExists(uploadStatus);
    }

    public Optional<UploadStatus> statusById(String id,
                                             TenantContext tenantContext) {
        Optional<UploadStatus> uploadStatusOrEmpty = uploadStatusRepository.getById(id, tenantContext);

        uploadStatusOrEmpty
                .filter(needsUpdateSpecification)
                .ifPresent(uploadStatus ->
                        reactor.put(UpdateStatusCommand.builder()
                                .tenantContext(tenantContext)
                                .uploadTrackingId(uploadStatus.getUploadTrackingId())
                                .build()));

        uploadStatusOrEmpty
                .filter(failedSpecification)
                .ifPresent(uploadStatus -> uploadStatus.fillInErrors(txErrorCollector));

        return uploadStatusOrEmpty;
    }

    public SearchResponse statusByApplication(String application,
                                              TenantContext tenantContext,
                                              Optional<Integer> pageSize,
                                              Optional<String> pageCursor) {
        SearchResponse searchResponse = uploadStatusRepository.getByApplication(
                application, tenantContext, pageSize, pageCursor);
        searchResponse.getUploadStatuses().stream()
                .filter(needsUpdateSpecification)
                .forEach(uploadStatus -> reactor.put(UpdateStatusCommand.builder()
                        .tenantContext(tenantContext)
                        .uploadTrackingId(uploadStatus.getUploadTrackingId())
                        .build()));
        return searchResponse;
    }

    public SearchResponse statusByApplicationAndType(String application,
                                                     String type,
                                                     TenantContext tenantContext,
                                                     Optional<Integer> pageSize,
                                                     Optional<String> pageCursor) {
        SearchResponse searchResponse = uploadStatusRepository.getByApplicationAndType(
                application, type, tenantContext, pageSize, pageCursor);
        searchResponse.getUploadStatuses().stream()
                .filter(needsUpdateSpecification)
                .forEach(uploadStatus -> reactor.put(UpdateStatusCommand.builder()
                        .tenantContext(tenantContext)
                        .uploadTrackingId(uploadStatus.getUploadTrackingId())
                        .build()));
        return searchResponse;
    }
}
