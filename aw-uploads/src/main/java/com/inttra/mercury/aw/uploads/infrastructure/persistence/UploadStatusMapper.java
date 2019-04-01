package com.inttra.mercury.aw.uploads.infrastructure.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.aw.uploads.domain.UploadStatus;

@Singleton
public final class UploadStatusMapper {
    private final UploadStatusDynamoDBKeyFactory uploadStatusDynamoDBKeyFactory;

    @Inject
    public UploadStatusMapper(UploadStatusDynamoDBKeyFactory uploadStatusDynamoDBKeyFactory) {
        this.uploadStatusDynamoDBKeyFactory = uploadStatusDynamoDBKeyFactory;
    }

    public UploadStatusDynamoDB toUploadStatusDynamoDB(UploadStatus uploadStatus) {
        return UploadStatusDynamoDB.builder()
                .fileName(uploadStatus.getFileName())
                .dataApplication(uploadStatus.getDataApplication())
                .errors(uploadStatus.getErrors())
                .globalParticipantId(uploadStatus.getGlobalParticipantId())
                .statusType(uploadStatus.getStatusType())
                .type(uploadStatus.getType())
                .uploadedBy(uploadStatus.getUploadedBy())
                .uploadDate(uploadStatus.getUploadDate())
                .lastUpdateDateTime(uploadStatus.getLastUpdateDateTime())
                .uploadTrackingId(uploadStatus.getUploadTrackingId())
                .version(uploadStatus.getVersion())
                .searchByAppHashKey(uploadStatusDynamoDBKeyFactory
                        .searchByAppHashKey(
                                uploadStatus.getGlobalParticipantId(),
                                uploadStatus.getDataApplication()))
                .searchByAppAndTypeHashKey(uploadStatusDynamoDBKeyFactory
                        .searchByAppAndTypeHashKey(
                                uploadStatus.getGlobalParticipantId(),
                                uploadStatus.getDataApplication(),
                                uploadStatus.getType()))
                .amountOfItems(uploadStatus.getAmountOfItems())
                .amountOfSuccessfulItems(uploadStatus.getAmountOfSuccessfulItems())
                .amountOfFailedItems(uploadStatus.getAmountOfFailedItems())
                .build();
    }

    public UploadStatus toUploadStatus(UploadStatusDynamoDB uploadStatusDynamoDB) {
        return new UploadStatus(
                uploadStatusDynamoDB.getFileName(),
                uploadStatusDynamoDB.getDataApplication(),
                uploadStatusDynamoDB.getType(),
                uploadStatusDynamoDB.getUploadTrackingId(),
                uploadStatusDynamoDB.getUploadDate(),
                uploadStatusDynamoDB.getLastUpdateDateTime(),
                uploadStatusDynamoDB.getGlobalParticipantId(),
                uploadStatusDynamoDB.getUploadedBy(),
                uploadStatusDynamoDB.getStatusType(),
                uploadStatusDynamoDB.getVersion(),
                uploadStatusDynamoDB.getErrors(),
                uploadStatusDynamoDB.getAmountOfItems(),
                uploadStatusDynamoDB.getAmountOfSuccessfulItems(),
                uploadStatusDynamoDB.getAmountOfFailedItems()
        );
    }
}
