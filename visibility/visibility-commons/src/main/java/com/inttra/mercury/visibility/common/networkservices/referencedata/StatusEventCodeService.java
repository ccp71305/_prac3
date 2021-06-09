package com.inttra.mercury.visibility.common.networkservices.referencedata;

import com.google.inject.ImplementedBy;

import java.util.Set;

@ImplementedBy(StatusEventCodeServiceImpl.class)
public interface StatusEventCodeService {
    Set<String> getAllStatusEventCodes();
    boolean isStatusEventCodeFound(String eventCode);
}
