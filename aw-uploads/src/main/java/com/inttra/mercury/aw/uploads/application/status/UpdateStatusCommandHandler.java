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
    private static final String SIZE = "size";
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
        Optional<UploadStatus> uploadStatus = uploadStatusRepository.getById(command.getUploadTrackingId(), command.getTenantContext());
        if (!uploadStatus.isPresent()) {
            log.info("Requested status update for non existing status {} for this tenant {}.",
                    command.getUploadTrackingId(), command.getTenantContext().getGlobalParticipantId());
            return;
        }
        if (!uploadStatus.filter(needsUpdate).isPresent()) {
            log.info("Status update is not needed for status {} with state {}.",
                    command.getUploadTrackingId(), uploadStatus.get().getStatusType());
            return;
        }

        TxTrackingWorkflowList rootWorkflow = getTx(AppianWayConstants.Projection.UPLOAD_TRACKING_ID,
                command.getUploadTrackingId(), MAX_WORKFLOWS_DEPTH);
        Optional<String> failedRootTxError = rootWorkflow.getWorkflows().stream()
                .map(TxTrackingWorkflow::getErrorMessage)
                .filter(Objects::nonNull)
                .findFirst();

        if (failedRootTxError.isPresent()) {
            statusUpdateService.markFailed(command, ImmutableList.of(failedRootTxError.get()));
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
                statusUpdateService.markFailed(command,
                        errorMessage != null ? ImmutableList.of(errorMessage) : ImmutableList.of());
            } else {
                statusUpdateService.statusChecked(command);
            }
            return;
        }
        TxTrackingWorkflowList successWorkflows = getTx(AppianWayConstants.Token.UPLOAD_TRACKING_SUCCESS,
                command.getUploadTrackingId(), SIZE1);
        if (successWorkflows.getTotal() == batchSize) {
            // even if there are failures - retry attempt was successful
            statusUpdateService.markSuccessful(command);
        } else {
            TxTrackingWorkflowList failedWorkflows = getTx(AppianWayConstants.Token.UPLOAD_TRACKING_FAILURE,
                    command.getUploadTrackingId(), SIZE1);
            if (failedWorkflows.getTotal() >= batchSize) {
                statusUpdateService.markFailed(command, emptyList());
            } else {
                statusUpdateService.statusChecked(command);
            }
        }
    }

    private TxTrackingWorkflowList getTx(String field, String uploadTrackingId, int size) {
        ImmutableMap<String, String> queryParams = ImmutableMap.of(
                field, uploadTrackingId,
                SIZE, String.valueOf(size));
        return txTrackingByKeyValueClient.workflowsByKeyValue(queryParams);
    }

}
