package com.inttra.mercury.bl.elasticsearch.query;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Implements Elasticsearch Simple Query String Query described here:
 * https://www.elastic.co/guide/en/elasticsearch/reference/6.0/query-dsl-simple-query-string-query.html
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonSerialize(using = SimpleQueryStringSerializer.class)
public class SimpleQueryString implements QueryComponent<String> {

	private String query;
	
	private List<String> fields;
	
}
