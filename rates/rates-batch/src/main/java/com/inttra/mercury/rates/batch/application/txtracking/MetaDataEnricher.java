package com.inttra.mercury.rates.batch.application.txtracking;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.appianway.AppianWayConstants;
import com.inttra.atlantida.appianway.MetaData;
import com.inttra.atlantida.id.IdFactory;

import java.util.Arrays;
import java.util.Base64;
import java.util.Map;

@Singleton
public final class MetaDataEnricher {
    private static final String INTTRA_COMPANY_ID = "1000";

    private final IdFactory idFactory;

    @Inject
    public MetaDataEnricher(IdFactory idFactory) {
        this.idFactory = idFactory;
    }

    public void enrich(MetaData metaData) {
        Map<String, String> projections = metaData.getProjections();

        String pickupFilename = projections.get(AppianWayConstants.Projection.PICKUP_FILENAME);
        projections.put(AppianWayConstants.Projection.BASE64_PICKUP_FILENAME, base64Encode(pickupFilename));
        projections.put(AppianWayConstants.Projection.UPLOAD_TRACKING_ID, idFactory.get());
        projections.put(AppianWayConstants.Projection.INTTRA_COMPANY_ID, INTTRA_COMPANY_ID);
    }

    private String base64Encode(String pickupFilename) {
        return Arrays.toString(Base64.getEncoder().encode(pickupFilename.getBytes()));
    }
}
