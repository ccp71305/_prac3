package com.inttra.mercury.booking.resources;

import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import java.util.Iterator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.inttra.mercury.booking.elasticsearch.FieldSortSpec;

import io.swagger.converter.ModelConverter;
import io.swagger.converter.ModelConverterContext;
import io.swagger.models.Model;
import io.swagger.models.properties.Property;

public class BookingModelConverter implements ModelConverter {
	
	private static final Logger logger = LoggerFactory.getLogger(BookingModelConverter.class);

	@Override
	public Property resolveProperty(Type type, ModelConverterContext context, Annotation[] annotations,
			Iterator<ModelConverter> chain) {
		if (chain.hasNext()) {
			return chain.next().resolveProperty(type, context, annotations, chain);
		} else {
			return null;
		}
	}

	@Override
	public Model resolve(Type type, ModelConverterContext context, Iterator<ModelConverter> chain) {
		logger.debug(type.getTypeName());
		if (type.getTypeName().equals(SearchResponse.class.getTypeName())) {
			return SearchResponse.getModel(context);
		} else if (type.getTypeName().equals(FieldSortSpec.class.getTypeName())) {
			return FieldSortSpec.getModel(context);
		} else if (chain.hasNext()) {
			return chain.next().resolve(type, context, chain);
		} else {
			return null;
		}
	}

}
