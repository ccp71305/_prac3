package com.inttra.mercury.aw.uploads.application.status;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.aw.uploads.domain.NeedsUpdateSpecification;
import com.inttra.mercury.aw.uploads.domain.UploadStatus;
import com.inttra.mercury.aw.uploads.infrastructure.persistence.UploadStatusRepository;
import com.inttra.mercury.aw.uploads.infrastructure.reactor.Reactor;
import com.inttra.mercury.aw.uploads.infrastructure.tenancy.TenantContext;

import java.util.Optional;

@Singleton
public final class StatusService {
    private static final NeedsUpdateSpecification needsUpdateSpecification = new NeedsUpdateSpecification();

    private final UploadStatusRepository uploadStatusRepository;
    private final Reactor<UpdateStatusCommand> reactor;

    @Inject
    public StatusService(UploadStatusRepository uploadStatusRepository, Reactor<UpdateStatusCommand> reactor) {
        this.uploadStatusRepository = uploadStatusRepository;
        this.reactor = reactor;
    }

    public Optional<UploadStatus> statusById(String id,
                                             TenantContext tenantContext) {
        Optional<UploadStatus> uploadStatusOrEmpty = uploadStatusRepository.getById(id, tenantContext);
        uploadStatusOrEmpty
                .filter(needsUpdateSpecification)
                .ifPresent(uploadStatus ->
                        reactor.put(UpdateStatusCommand.builder()
                                .uploadTrackingId(uploadStatus.getUploadTrackingId())
                                .build()));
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
                        .uploadTrackingId(uploadStatus.getUploadTrackingId())
                        .build()));
        return searchResponse;
    }
}
