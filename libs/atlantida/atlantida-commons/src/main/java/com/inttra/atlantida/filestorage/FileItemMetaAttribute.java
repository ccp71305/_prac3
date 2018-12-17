package com.inttra.atlantida.filestorage;

import org.immutables.value.Value;

@Value.Immutable
public interface FileItemMetaAttribute {
    String getAttribute();

    String getValue();
}
