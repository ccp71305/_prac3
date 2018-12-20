package com.inttra.mercury.aw.uploads.application.status;

import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.appianway.AppianWayConstants;
import com.inttra.atlantida.network.txtracking.TxTrackingByKeyValueClient;
import com.inttra.atlantida.network.txtracking.TxTrackingWorkflow;
import com.inttra.atlantida.network.txtracking.TxTrackingWorkflowList;
import com.inttra.mercury.aw.uploads.domain.UploadStatus;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Singleton
public final class TxErrorCollector {
    private static final int ERRORS_COUNT_MAX = 1000;
    private static final String SIZE_KEY = "size";
    private static final String FROM_KEY = "from";

    private final TxTrackingByKeyValueClient txTrackingByKeyValueClient;

    @Inject
    public TxErrorCollector(TxTrackingByKeyValueClient txTrackingByKeyValueClient) {
        this.txTrackingByKeyValueClient = txTrackingByKeyValueClient;
    }

    public List<String> collectErrorsFor(UploadStatus uploadStatus) {
        TxTrackingWorkflowList initialTxWorkflowList = fetchErrors(uploadStatus.getUploadTrackingId(), 0);

        if (initialTxWorkflowList.getTotal() > ERRORS_COUNT_MAX) {
            // fetch tail to get errors list from the beginning (default sort is time desc)
            int from = initialTxWorkflowList.getTotal() - ERRORS_COUNT_MAX;
            TxTrackingWorkflowList txTrackingWorkflowList = fetchErrors(uploadStatus.getUploadTrackingId(), from);
            return transform(txTrackingWorkflowList.getWorkflows());
        }
        return transform(initialTxWorkflowList.getWorkflows());
    }

    private List<String> transform(List<? extends TxTrackingWorkflow> workflows) {
        return workflows.stream()
                .sorted(Comparator.comparing(TxTrackingWorkflow::getEndTimestamp))
                .map(TxTrackingWorkflow::getErrorMessage)
                .distinct()
                .collect(Collectors.toList());
    }

    private TxTrackingWorkflowList fetchErrors(String uploadTrackingId, int from) {
        ImmutableMap<String, String> queryParams = ImmutableMap.of(
                AppianWayConstants.Token.UPLOAD_TRACKING_FAILURE, uploadTrackingId,
                SIZE_KEY, String.valueOf(ERRORS_COUNT_MAX),
                FROM_KEY, String.valueOf(from)
        );
        return txTrackingByKeyValueClient.workflowsByKeyValue(queryParams);
    }
}
