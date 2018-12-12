package com.inttra.mercury.aw.uploads.application.upload;

import com.google.inject.Singleton;
import com.inttra.atlantida.filestorage.FileMetaData;
import com.inttra.atlantida.filestorage.ImmutableFileItemMetaAttribute;
import com.inttra.atlantida.filestorage.ImmutableFileMetaData;
import com.inttra.mercury.aw.uploads.infrastructure.tenancy.TenantContext;

import static com.inttra.atlantida.appianway.AppianWayConstants.Projection;
import static java.util.Arrays.asList;

@Singleton
public final class StorageItemMetaDataBuilder {
    public FileMetaData create(String fileName, String uniqueId, TenantContext tenantContext) {
        return ImmutableFileMetaData.builder()
                .addAllMetaData(asList(
                        fileItemMetaAttribute(Projection.UPLOAD_TRACKING_ID, uniqueId),
                        fileItemMetaAttribute(Projection.PICKUP_FILENAME, fileName),
                        fileItemMetaAttribute(Projection.INTTRA_COMPANY_ID, tenantContext.getCompanyId().toString()),
                        fileItemMetaAttribute(Projection.USER_ID_ATTRIBUTE, tenantContext.getUserId().toString()),
                        fileItemMetaAttribute(Projection.LOGIN_NAME_ATTRIBUTE, tenantContext.getLoginName()),
                        fileItemMetaAttribute(Projection.FIRST_NAME_ATTRIBUTE, tenantContext.getFirstName()),
                        fileItemMetaAttribute(Projection.SUR_NAME_ATTRIBUTE, tenantContext.getSurName())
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
