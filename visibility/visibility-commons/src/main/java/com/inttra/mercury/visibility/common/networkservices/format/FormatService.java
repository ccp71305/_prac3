package com.inttra.mercury.visibility.common.networkservices.format;

import com.google.inject.ImplementedBy;
import com.inttra.mercury.visibility.common.networkservices.format.model.Format;

@ImplementedBy(FormatServiceImpl.class)
public interface FormatService {
    Format getFormat(String id);
}
