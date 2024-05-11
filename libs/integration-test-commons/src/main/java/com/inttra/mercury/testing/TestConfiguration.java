package com.inttra.mercury.testing;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.base.MyPooledDataSourceFactory;
import lombok.Data;

@Data
public class TestConfiguration {
    private boolean embedded;

    private MyPooledDataSourceFactory database;

    @JsonProperty("database")
    public void setDataSourceFactory(MyPooledDataSourceFactory factory) {
        this.database = factory;
    }

    @JsonProperty("database")
    public MyPooledDataSourceFactory getDataSourceFactory() {
        return database;
    }
}
