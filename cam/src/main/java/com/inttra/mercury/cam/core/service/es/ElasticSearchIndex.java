package com.inttra.mercury.cam.core.service.es;

public enum ElasticSearchIndex {
    CUSTOMER("customers", "customer");
    private final String indexName;
    private final String indexType;

    ElasticSearchIndex(String indexName, String indexType) {
        this.indexName = indexName;
        this.indexType = indexType;
    }

    public String getIndexName() {
        return indexName;
    }

    public String getIndexType() {
        return indexType;
    }
}
