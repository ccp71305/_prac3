package com.inttra.mercury.oceanschedules.portpair.generator.elastic;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;


@Data
public class IndexDetail {

    private String health;
    private String status;
    private String index;
    private String uuid;
    private String pri;
    private String rep;
    @JsonProperty("docs.count")
    private String docsCount;
    @JsonProperty("docs.deleted")
    private String docsDeleted;
    @JsonProperty("store.size")
    private String storeSize;
    @JsonProperty("pri.store.size")
    private String priStoreSize;
    @JsonProperty("creation.date.string")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    private Date creationDate;
}
