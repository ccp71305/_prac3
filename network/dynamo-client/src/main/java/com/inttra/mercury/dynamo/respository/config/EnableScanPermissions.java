package com.inttra.mercury.dynamo.respository.config;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class EnableScanPermissions {

    boolean isFindAllUnpaginatedScanEnabled;

    boolean isFindAllUnpaginatedScanCountEnabled;

    boolean isDeleteAllUnpaginatedScanEnabled;

    boolean isCountUnpaginatedScanEnabled;

}
