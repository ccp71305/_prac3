package com.inttra.mercury.oceanschedulesloader.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * This class list the attributes needed to define an Elasticsearch instance
 */
@Data
public class ElasticSearchConfig implements Serializable {
    private String es_node;
    private String es_port;
    private String es_resource;
    private String es_index_alias;
    private String es_index_base_name;
    private Boolean requires_authorization;

    /**
     * Check that each field is not null and has a non-empty value
     * @return True = one or more fields are missing a value or null
     * False = all fields are valid
     */
    public  boolean isInvalid() {
        return es_node == null ||
                es_node.trim().isEmpty() ||
                es_port == null ||
                es_port.trim().isEmpty() ||
                es_resource == null ||
                es_resource.trim().isEmpty() ||
                es_index_alias == null ||
                es_index_alias.trim().isEmpty() ||
                es_index_base_name == null ||
                es_index_base_name.trim().isEmpty() ||
                requires_authorization == null;
    }
}
