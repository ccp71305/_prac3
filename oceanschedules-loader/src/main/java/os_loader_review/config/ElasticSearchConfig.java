package os_loader_review.config;

import lombok.Data;
import lombok.NonNull;

/**
 * Elasticsearch attributes
 */
@Data
public class ElasticSearchConfig {
    private String es_node;
    private String es_port;
    private String es_resource;
    private String es_index_alias;
    private String es_index_base_name;
}
