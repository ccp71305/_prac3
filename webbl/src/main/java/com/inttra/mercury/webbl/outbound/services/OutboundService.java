package com.inttra.mercury.webbl.outbound.services;

import com.inttra.mercury.cloudsdk.notification.workflow.MetaData;
import com.inttra.mercury.networkservices.subscription.model.Action;
import com.inttra.mercury.webbl.model.BLVersion;
import com.inttra.mercury.webbl.validation.ValidationError;

import java.util.List;

public interface OutboundService {

    void processOutbound(BLVersion blVersion, MetaData metaData, List<ValidationError> errors);

    void processError(MetaData metaData, List<ValidationError> errors);

    /**
     * Reprocesses outbound messages for a given BLVersion and MetaData.
     *
     * @param blVersion the BLVersion to reprocess
     * @param metaData  the MetaData associated with the reprocessing
     * @param errors    the list of ValidationErrors encountered during initial processing
     * @return a list of Actions to be taken after reprocessing
     */
    List<Action> reprocessOutbound(BLVersion blVersion, MetaData metaData, List<ValidationError> errors);

    List<Action> reprocessEmail(String inttraReferenceNumber, String sequenceNumber, Integer inttraCompanyId, String email);
}
