package os_loader_review.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Configuration class - YAML file will be mapped into this class
 */
@Data
public class OceanSchedulesLoaderConfig {

    @JsonProperty
    private ElasticSearchConfig elasticSearchConfig;

    @JsonProperty
    private S3Config s3Config;

}
