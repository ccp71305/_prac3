package com.inttra.mercury.visibility.common.networkservices.referencedata;

import java.util.Set;

public interface StatusEventCodeService {
    Set<String> getAllStatusEventCodes();
    boolean isStatusEventCodeFound(String eventCode);
}
