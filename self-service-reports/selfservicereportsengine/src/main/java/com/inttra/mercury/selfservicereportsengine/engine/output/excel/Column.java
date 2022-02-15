package com.inttra.mercury.selfservicereportsengine.engine.output.excel;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface Column {
    int index() default 0;
}
