package com.inttra.mercury.bl.model;

public enum DocumentType {

    WAVEBL_BASE_64_COMPRESSED_PDF(".pdf"), // TODO :remove this
    PDF(".pdf"),
    JSON(".json");

    private String fileSuffix;

    DocumentType(String fileSuffix) {
        this.fileSuffix = fileSuffix;
    }

    public String getFileSuffix() {
        return fileSuffix;
    }
}
