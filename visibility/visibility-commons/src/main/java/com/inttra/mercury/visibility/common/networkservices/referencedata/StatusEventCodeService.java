package com.inttra.mercury.visibility.common.networkservices.referencedata;

import com.google.inject.ImplementedBy;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.StatusEventCode;

import java.util.Optional;
import java.util.Set;

@ImplementedBy(StatusEventCodeServiceImpl.class)
public interface StatusEventCodeService {
    Optional<StatusEventCode> getStatusEventCode(String eventCode);
    Set<String> getAllStatusEventCodes();
    boolean isStatusEventCodeFound(String eventCode);
}
