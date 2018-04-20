package com.inttra.mercury.booking.resources;

import java.util.List;

import javax.validation.constraints.NotNull;

import org.hibernate.validator.constraints.NotEmpty;

import com.inttra.mercury.booking.elasticsearch.ElasticsearchSupport;
import com.inttra.mercury.booking.elasticsearch.FieldSortSpec;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class SimpleSearchRequest {

	@ApiModelProperty(value = "Return results starting at the (zero-based) offset, default " + ElasticsearchSupport.DEFAULT_FROM, required = false)
	private long from = ElasticsearchSupport.DEFAULT_FROM;
	
	@ApiModelProperty(value = "Return up to this many results, default " + ElasticsearchSupport.DEFAULT_SIZE, required = false)
	private long size = ElasticsearchSupport.DEFAULT_SIZE;
	
	@ApiModelProperty(value = "Sort specifications for results", required = false)
	private List<FieldSortSpec> sort;
	
	@ApiModelProperty(value = "Additional filters", required = false)
	private SearchFilters filters;
	
	@NotNull
	@NotEmpty
	@ApiModelProperty(value = "Query string", required = true)
	private String query;

}
