package com.inttra.mercury.oceanschedulesloader.config;

import lombok.Data;

/**
 *
 */
@Data
public class ElasticSearchConfig {

    private String es_node;
    private String es_port;
    private String es_resource;
    private String es_index_alias;
    private String es_index_base_name;

}
