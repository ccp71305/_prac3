package com.inttra.mercury.aw.uploads.domain;

import java.util.function.Predicate;

public class NeedsUpdateSpecification implements Predicate<UploadStatus> {
    @Override
    public boolean test(UploadStatus uploadStatus) {
        return uploadStatus.getStatusType() == StatusType.PROCESSING;
    }
}
