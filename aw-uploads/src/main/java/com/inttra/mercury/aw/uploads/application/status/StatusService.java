package com.inttra.mercury.aw.uploads.application.status;

import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.appianway.AppianWayConstants;
import com.inttra.atlantida.network.txtracking.TxTrackingByKeyValueClient;
import com.inttra.atlantida.network.txtracking.TxTrackingWorkflow;
import com.inttra.atlantida.network.txtracking.TxTrackingWorkflowList;
import com.inttra.mercury.aw.uploads.domain.FailedStatusSpecification;
import com.inttra.mercury.aw.uploads.domain.NeedsUpdateSpecification;
import com.inttra.mercury.aw.uploads.domain.UploadStatus;
import com.inttra.mercury.aw.uploads.infrastructure.persistence.UploadStatusRepository;
import com.inttra.mercury.aw.uploads.infrastructure.reactor.Reactor;
import com.inttra.mercury.aw.uploads.infrastructure.tenancy.TenantContext;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Singleton
public final class StatusService {
    private static final NeedsUpdateSpecification needsUpdateSpecification = new NeedsUpdateSpecification();
    private static final FailedStatusSpecification failedSpecification = new FailedStatusSpecification();
    private static final int ERRORS_COUNT_MAX = 50;
    private static final String SIZE = "size";
    private static final long SECONDS_IN_DAY = 60 * 60 * 24;

    private final UploadStatusRepository uploadStatusRepository;
    private final Reactor<UpdateStatusCommand> reactor;
    private final TxTrackingByKeyValueClient txTrackingByKeyValueClient;

    @Inject
    public StatusService(UploadStatusRepository uploadStatusRepository,
                         Reactor<UpdateStatusCommand> reactor,
                         TxTrackingByKeyValueClient txTrackingByKeyValueClient) {
        this.uploadStatusRepository = uploadStatusRepository;
        this.reactor = reactor;
        this.txTrackingByKeyValueClient = txTrackingByKeyValueClient;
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
        collectErrorMessages(uploadStatusOrEmpty);

        return uploadStatusOrEmpty;
    }

    private void collectErrorMessages(Optional<UploadStatus> uploadStatusOrEmpty) {
        uploadStatusOrEmpty
                .filter(failedSpecification)
                .ifPresent(status -> {
                    ImmutableMap<String, String> queryParams = ImmutableMap.of(
                            AppianWayConstants.Token.UPLOAD_TRACKING_FAILURE, status.getUploadTrackingId(),
                            SIZE, String.valueOf(ERRORS_COUNT_MAX));
                    TxTrackingWorkflowList txTrackingWorkflowList = txTrackingByKeyValueClient.workflowsByKeyValue(queryParams);
                    if (txTrackingWorkflowList.getWorkflows() != null) {
                        List<String> errors = txTrackingWorkflowList.getWorkflows().stream()
                                .sorted(Comparator.comparing(TxTrackingWorkflow::getEndTimestamp))
                                .map(TxTrackingWorkflow::getErrorMessage)
                                .distinct()
                                .collect(Collectors.toList());
                        status.markFailed(errors);
                    }
                });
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
