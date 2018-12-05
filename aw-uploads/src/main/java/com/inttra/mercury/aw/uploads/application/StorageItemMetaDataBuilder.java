package com.inttra.mercury.aw.uploads.application;

import com.google.inject.Singleton;
import com.inttra.atlantida.filestorage.FileMetaData;
import com.inttra.atlantida.filestorage.ImmutableFileItemMetaAttribute;
import com.inttra.atlantida.filestorage.ImmutableFileMetaData;
import com.inttra.mercury.aw.uploads.infrastructure.tenancy.TenantContext;

import static java.util.Arrays.asList;

@Singleton
public final class StorageItemMetaDataBuilder {
    private static final String UPLOAD_TRACKING_ID_ATTRIBUTE = "upload-tracking-id";
    private static final String SOURCE_ATTRIBUTE = "source";
    private static final String FILE_NAME_ATTRIBUTE = "filename";
    private static final String COMPANY_ID_ATTRIBUTE = "company-id";
    private static final String GLOBAL_PARTICIPANT_ID_ATTRIBUTE = "global-participant-id";
    private static final String NETWORK_PARTICIPANT_ID_ATTRIBUTE = "network-participant-id";
    private static final String USER_ID_ATTRIBUTE = "user-id";
    private static final String LOGIN_NAME_ATTRIBUTE = "loginname";
    private static final String FIRST_NAME_ATTRIBUTE = "firstname";
    private static final String SUR_NAME_ATTRIBUTE = "surname";

    private static final String SOURCE_VALUE = "aw-uploads";

    public FileMetaData create(String fileName, String uniqueId, TenantContext tenantContext) {
        return ImmutableFileMetaData.builder()
                .addAllMetaData(asList(
                        fileItemMetaAttribute(UPLOAD_TRACKING_ID_ATTRIBUTE, uniqueId),
                        fileItemMetaAttribute(SOURCE_ATTRIBUTE, SOURCE_VALUE),
                        fileItemMetaAttribute(FILE_NAME_ATTRIBUTE, fileName),
                        fileItemMetaAttribute(COMPANY_ID_ATTRIBUTE, tenantContext.getCompanyId().toString()),
                        fileItemMetaAttribute(GLOBAL_PARTICIPANT_ID_ATTRIBUTE, Integer.toString(tenantContext.getGlobalParticipantId())),
                        fileItemMetaAttribute(NETWORK_PARTICIPANT_ID_ATTRIBUTE, tenantContext.getNetworkParticipantId().toString()),
                        fileItemMetaAttribute(USER_ID_ATTRIBUTE, tenantContext.getUserId().toString()),
                        fileItemMetaAttribute(LOGIN_NAME_ATTRIBUTE, tenantContext.getLoginName()),
                        fileItemMetaAttribute(FIRST_NAME_ATTRIBUTE, tenantContext.getFirstName()),
                        fileItemMetaAttribute(SUR_NAME_ATTRIBUTE, tenantContext.getSurName())
                ))
                .build();
    }

    private ImmutableFileItemMetaAttribute fileItemMetaAttribute(String attribute, String value) {
        return ImmutableFileItemMetaAttribute.builder()
                .attribute(attribute)
                .value(value)
                .build();
    }
}
