package com.inttra.mercury.aw.uploads.application.status;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.inttra.atlantida.appianway.AppianWayConstants;
import com.inttra.atlantida.network.txtracking.TxTrackingByKeyValueClient;
import com.inttra.atlantida.network.txtracking.TxTrackingWorkflow;
import com.inttra.atlantida.network.txtracking.TxTrackingWorkflowList;
import com.inttra.mercury.aw.uploads.domain.NeedsUpdateSpecification;
import com.inttra.mercury.aw.uploads.domain.UploadStatus;
import com.inttra.mercury.aw.uploads.infrastructure.persistence.UploadStatusRepository;
import com.inttra.mercury.aw.uploads.infrastructure.reactor.CommandHandler;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;
import java.util.Optional;

import static com.inttra.atlantida.appianway.AppianWayConstants.Events.STATUS_FAILURE;
import static java.util.Collections.emptyList;

@Slf4j
public final class UpdateStatusCommandHandler implements CommandHandler<UpdateStatusCommand> {
    private static final int NO_BATCH_SIZE = -1;
    private static final String SIZE_KEY_NAME = "size";
    private static final int SIZE1 = 1;
    private static final int MAX_WORKFLOWS_DEPTH = 50;
    private final TxTrackingByKeyValueClient txTrackingByKeyValueClient;
    private final StatusUpdateService statusUpdateService;
    private final UploadStatusRepository uploadStatusRepository;
    private final NeedsUpdateSpecification needsUpdate = new NeedsUpdateSpecification();

    @Inject
    public UpdateStatusCommandHandler(TxTrackingByKeyValueClient txTrackingByKeyValueClient,
                                      StatusUpdateService statusUpdateService,
                                      UploadStatusRepository uploadStatusRepository) {
        this.txTrackingByKeyValueClient = txTrackingByKeyValueClient;
        this.statusUpdateService = statusUpdateService;
        this.uploadStatusRepository = uploadStatusRepository;
    }

    @Override
    public void handle(UpdateStatusCommand command) {
        Optional<UploadStatus> uploadStatusOrEmpty = uploadStatusRepository.getById(
                command.getUploadTrackingId(), command.getTenantContext());
        if (!uploadStatusOrEmpty.isPresent()) {
            log.info("Requested status update for non existing status {} for this tenant {}.",
                    command.getUploadTrackingId(), command.getTenantContext().getGlobalParticipantId());
            return;
        }
        if (!uploadStatusOrEmpty.filter(needsUpdate).isPresent()) {
            log.info("Status update is not needed for status {} with state {}.",
                    command.getUploadTrackingId(), uploadStatusOrEmpty.get().getStatusType());
            return;
        }
        UploadStatus uploadStatus = uploadStatusOrEmpty.get();

        TxTrackingWorkflowList rootWorkflow = getTx(AppianWayConstants.Projection.UPLOAD_TRACKING_ID,
                command.getUploadTrackingId(), MAX_WORKFLOWS_DEPTH);
        Optional<String> failedRootTxError = rootWorkflow.getWorkflows().stream()
                .map(TxTrackingWorkflow::getErrorMessage)
                .filter(Objects::nonNull)
                .findFirst();

        if (failedRootTxError.isPresent()) {
            statusUpdateService.markFailed(uploadStatus, ImmutableList.of(failedRootTxError.get()));
            return;
        }

        int batchSize = rootWorkflow.getWorkflows().stream()
                .map(TxTrackingWorkflow::getBatchSize)
                .filter(Objects::nonNull)
                .findFirst().orElse(NO_BATCH_SIZE);
        if (batchSize == NO_BATCH_SIZE) {
            Optional<? extends TxTrackingWorkflow> failedWorkflow = rootWorkflow.getWorkflows().stream()
                    .filter(workflow -> STATUS_FAILURE.equals(workflow.getStatus()))
                    .filter(workflow -> workflow.getBatchSize() == NO_BATCH_SIZE)
                    .findAny();
            if (failedWorkflow.isPresent()) {
                String errorMessage = failedWorkflow.get().getErrorMessage();
                statusUpdateService.markFailed(uploadStatus,
                        errorMessage != null ? ImmutableList.of(errorMessage) : ImmutableList.of());
            } else {
                statusUpdateService.statusChecked(uploadStatus);
            }
            return;
        }
        TxTrackingWorkflowList successWorkflows = getTx(AppianWayConstants.Token.UPLOAD_TRACKING_SUCCESS,
                command.getUploadTrackingId(), SIZE1);
        if (successWorkflows.getTotal() == batchSize) {
            // even if there are failures - retry attempt was successful
            statusUpdateService.markSuccessful(uploadStatus);
        } else {
            TxTrackingWorkflowList failedWorkflows = getTx(AppianWayConstants.Token.UPLOAD_TRACKING_FAILURE,
                    command.getUploadTrackingId(), SIZE1);
            if (failedWorkflows.getTotal() >= batchSize) {
                statusUpdateService.markFailed(uploadStatus, emptyList());
            } else {
                statusUpdateService.statusChecked(uploadStatus);
            }
        }
    }

    private TxTrackingWorkflowList getTx(String field, String uploadTrackingId, int size) {
        ImmutableMap<String, String> queryParams = ImmutableMap.of(
                field, uploadTrackingId,
                SIZE_KEY_NAME, String.valueOf(size));
        return txTrackingByKeyValueClient.workflowsByKeyValue(queryParams);
    }

}
