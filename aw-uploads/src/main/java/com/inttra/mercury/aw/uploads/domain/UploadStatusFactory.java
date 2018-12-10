package com.inttra.mercury.aw.uploads.domain;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import com.inttra.mercury.aw.uploads.infrastructure.id.IdFactory;
import com.inttra.mercury.aw.uploads.infrastructure.tenancy.TenantContext;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Collections;

@Singleton
public class UploadStatusFactory {
    private final Provider<Clock> clock;
    private final IdFactory idFactory;

    @Inject
    public UploadStatusFactory(Provider<Clock> clock, IdFactory idFactory) {
        this.clock = clock;
        this.idFactory = idFactory;
    }

    public UploadStatus createForNewUpload(
            String fileName,
            String dataApplication,
            String type,
            TenantContext tenantContext) {
        return new UploadStatus(
                fileName,
                dataApplication,
                type,
                idFactory.get(),
                LocalDateTime.now(clock.get()),
                tenantContext.getGlobalParticipantId(),
                tenantContext.getUserName(),
                StatusType.PROCESSING,
                null,
                Collections.emptyList()
        );
    }
}
