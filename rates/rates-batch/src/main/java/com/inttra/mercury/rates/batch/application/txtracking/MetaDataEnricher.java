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
    private static final String LOGIN_NAME = "SYSTEM";
    private static final String FIRST_NAME = "SYSTEM";
    private static final String SUR_NAME = "SYSTEM";
    private static final String USER_ID = "1001";
    private static final String COMPANY_ID = "1000";

    private final IdFactory idFactory;

    @Inject
    public MetaDataEnricher(IdFactory idFactory) {
        this.idFactory = idFactory;
    }

    public void enrich(MetaData metaData) {
        Map<String, String> projections = metaData.getProjections();

        projections.put(AppianWayConstants.Projection.UPLOAD_TRACKING_ID, idFactory.get());

        String pickupFilename = projections.get(AppianWayConstants.Projection.PICKUP_FILENAME);
        projections.put(AppianWayConstants.Projection.BASE64_PICKUP_FILENAME, base64Encode(pickupFilename));

        projections.put(AppianWayConstants.Projection.INTTRA_COMPANY_ID, COMPANY_ID);
        projections.put(AppianWayConstants.Projection.USER_ID_ATTRIBUTE, USER_ID);
        projections.put(AppianWayConstants.Projection.LOGIN_NAME_ATTRIBUTE, LOGIN_NAME);
        projections.put(AppianWayConstants.Projection.FIRST_NAME_ATTRIBUTE, FIRST_NAME);
        projections.put(AppianWayConstants.Projection.SUR_NAME_ATTRIBUTE, SUR_NAME);
    }

    private String base64Encode(String pickupFilename) {
        return Arrays.toString(Base64.getEncoder().encode(pickupFilename.getBytes()));
    }
}
