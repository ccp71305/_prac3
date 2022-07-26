package com.inttra.mercury.selfservicereportsengine.engine.output.excel;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Collection of Excel GroupedHeaders
 */
@Retention(RetentionPolicy.RUNTIME)
public @interface GroupHeaders {
    GroupHeader[] value();
}
