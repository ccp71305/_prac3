package com.inttra.mercury.webbl.outbound.services;

import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.networkservices.subscription.model.Action;
import com.inttra.mercury.webbl.model.BLVersion;
import com.inttra.mercury.webbl.validation.ValidationError;

import java.util.List;

public interface OutboundService {

    void processOutbound(BLVersion blVersion, MetaData metaData, List<ValidationError> errors);

    void processError(MetaData metaData, List<ValidationError> errors);


    List<Action> reprocessOutbound(BLVersion blVersion, MetaData metaData, List<ValidationError> errors);

    List<Action> reprocessEmail(String inttraReferenceNumber, String sequenceNumber, Integer inttraCompanyId, String email);
}
