package com.inttra.mercury.dynamo.respository.config;

import lombok.Builder;
import lombok.Value;

@Builder
@Value
public class DynamoDBAccessConfig {

    private Class domainType;

    private boolean isRangeKeyAware;

    private boolean isCompositeHashAndRangeKey;

    private EnableScanPermissions enableScanPermissions;

}
