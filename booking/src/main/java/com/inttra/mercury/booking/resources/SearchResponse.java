package com.inttra.mercury.booking.resources;

import java.lang.annotation.Annotation;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.inttra.mercury.booking.elasticsearch.IndexedBooking;

import io.swagger.converter.ModelConverterContext;
import io.swagger.models.Model;
import io.swagger.models.ModelImpl;
import io.swagger.models.properties.ArrayProperty;
import io.swagger.models.properties.LongProperty;
import io.swagger.models.properties.ObjectProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonSerialize(using = SearchResponseSerializer.class)
public class SearchResponse {

	private long from = 0;
	
	private long total = 0;
	
	private long size = 1000;
	
	private SearchResultSummary summary;
	
	private String results;
	
	public static final Model getModel(ModelConverterContext context) {
		ModelImpl model = new ModelImpl();
		model.setName("SearchResponse");

		LongProperty from = new LongProperty();
		from.setDescription("Results start at this (zero-based) offset");
		model.addProperty("from", from);
		
		LongProperty size = new LongProperty();
		size.setDescription("Number of results returned");
		model.addProperty("size", size);
		
		LongProperty total = new LongProperty();
		total.setDescription("Total number of results found");
		model.addProperty("total", total);
		
		Model summaryModel = context.resolve(SearchResultSummary.class);
		ObjectProperty summary = new ObjectProperty(summaryModel.getProperties());
		summary.setDescription("Summary of results");
		model.addProperty("summary", summary);
		
		ArrayProperty results = new ArrayProperty(context.resolveProperty(IndexedBooking.class, new Annotation[0]));
		results.setDescription("Search results");
		model.addProperty("results", results);
		
		return model;
	}

}
