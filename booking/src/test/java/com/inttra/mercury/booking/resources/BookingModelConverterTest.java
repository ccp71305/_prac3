package com.inttra.mercury.booking.resources;

import com.inttra.mercury.booking.elasticsearch.FieldSortSpec;
import io.swagger.converter.ModelConverter;
import io.swagger.converter.ModelConverterContext;
import io.swagger.models.Model;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import io.swagger.models.properties.Property;
import org.mockito.Mockito;

import java.lang.annotation.Annotation;
import java.util.Collections;
import java.util.List;

public class BookingModelConverterTest {
    @Test
    public void resolveProperty_returnsNullWhenChainIsEmpty() {
        BookingModelConverter converter = new BookingModelConverter();
        Property result = converter.resolveProperty(String.class, Mockito.mock(ModelConverterContext.class), new Annotation[0], Collections.emptyIterator());
        Assertions.assertThat(result).isNull();
    }

    @Test
    public void resolveProperty_delegatesToNextConverterInChain() {
        BookingModelConverter converter = new BookingModelConverter();
        ModelConverter nextConverter = Mockito.mock(ModelConverter.class);
        Property mockProperty = Mockito.mock(Property.class);
        Mockito.when(nextConverter.resolveProperty(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(mockProperty);

        Property result = converter.resolveProperty(String.class, Mockito.mock(ModelConverterContext.class), new Annotation[0], List.of(nextConverter).iterator());
        Assertions.assertThat(result).isEqualTo(mockProperty);
    }

    @Test
    public void resolve_returnsSearchResponseModelWhenTypeMatches() {
        BookingModelConverter converter = new BookingModelConverter();
        ModelConverterContext context = Mockito.mock(ModelConverterContext.class);
        Model mockModel = Mockito.mock(Model.class);
        Mockito.mockStatic(SearchResponse.class).when(() -> SearchResponse.getModel(context)).thenReturn(mockModel);

        Model result = converter.resolve(SearchResponse.class, context, Collections.emptyIterator());
        Assertions.assertThat(result).isEqualTo(mockModel);
    }

    @Test
    public void resolve_returnsFieldSortSpecModelWhenTypeMatches() {
        BookingModelConverter converter = new BookingModelConverter();
        ModelConverterContext context = Mockito.mock(ModelConverterContext.class);
        Model mockModel = Mockito.mock(Model.class);
        Mockito.mockStatic(FieldSortSpec.class).when(() -> FieldSortSpec.getModel(context)).thenReturn(mockModel);

        Model result = converter.resolve(FieldSortSpec.class, context, Collections.emptyIterator());
        Assertions.assertThat(result).isEqualTo(mockModel);
    }

    @Test
    public void resolve_delegatesToNextConverterInChainWhenTypeDoesNotMatch() {
        BookingModelConverter converter = new BookingModelConverter();
        ModelConverter nextConverter = Mockito.mock(ModelConverter.class);
        Model mockModel = Mockito.mock(Model.class);
        Mockito.when(nextConverter.resolve(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(mockModel);

        Model result = converter.resolve(String.class, Mockito.mock(ModelConverterContext.class), List.of(nextConverter).iterator());
        Assertions.assertThat(result).isEqualTo(mockModel);
    }

    @Test
    public void resolve_returnsNullWhenChainIsEmptyAndTypeDoesNotMatch() {
        BookingModelConverter converter = new BookingModelConverter();
        Model result = converter.resolve(String.class, Mockito.mock(ModelConverterContext.class), Collections.emptyIterator());
        Assertions.assertThat(result).isNull();
    }
}
