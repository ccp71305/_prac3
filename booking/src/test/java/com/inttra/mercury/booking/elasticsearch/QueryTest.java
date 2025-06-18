package com.inttra.mercury.booking.elasticsearch;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class QueryTest {

    @Test
    void constructorThrowsForNegativeFrom() {
        IllegalArgumentException ex = Assertions.assertThrows(IllegalArgumentException.class,
                () -> new Query(-1, 10));
        Assertions.assertTrue(ex.getMessage().contains("From parameter on query < 0"));
    }

    @Test
    void constructorThrowsForZeroSize() {
        IllegalArgumentException ex = Assertions.assertThrows(IllegalArgumentException.class,
                () -> new Query(0, 0));
        Assertions.assertTrue(ex.getMessage().contains("Size parameter on query < 1"));
    }

    @Test
    void constructorThrowsForNegativeSize() {
        IllegalArgumentException ex = Assertions.assertThrows(IllegalArgumentException.class,
                () -> new Query(0, -5));
        Assertions.assertTrue(ex.getMessage().contains("Size parameter on query < 1"));
    }

    @Test
    void constructorWithBoolSetsFields() {
        Bool bool = new Bool();
        Query query = new Query(1, 2, bool);
        Assertions.assertEquals(1, query.getFrom());
        Assertions.assertEquals(2, query.getSize());
        Assertions.assertEquals(bool, query.getBool());
    }

    @Test
    void constructorWithMultiMatchSetsFields() {
        MultiMatch multiMatch = new MultiMatch();
        Query query = new Query(1, 2, multiMatch);
        Assertions.assertEquals(multiMatch, query.getMultiMatch());
    }

    @Test
    void constructorWithNestedSetsFields() {
        Nested nested = new Nested();
        Query query = new Query(1, 2, nested);
        Assertions.assertEquals(nested, query.getNested());
    }

    @Test
    void constructorWithHasChildSetsFields() {
        HasChild hasChild = new HasChild();
        Query query = new Query(1, 2, hasChild);
        Assertions.assertEquals(hasChild, query.getHasChild());
    }

    @Test
    void constructorWithSimpleQueryStringSetsFields() {
        SimpleQueryString sqs = new SimpleQueryString();
        Query query = new Query(1, 2, sqs);
        Assertions.assertEquals(sqs, query.getSimpleQueryString());
    }

    @Test
    void scriptFieldsAndAggsAreInitialized() {
        Query query = new Query(0, 1);
        Assertions.assertNotNull(query.getScriptFields());
        Assertions.assertTrue(query.getScriptFields().isEmpty());
        Assertions.assertNotNull(query.getAggs());
        Assertions.assertTrue(query.getAggs().isEmpty());
    }

    @Test
    void settersAndGettersWorkForSort() {
        Query query = new Query(0, 1);
        Sort sort = new Sort();
        query.setSort(sort);
        Assertions.assertEquals(sort, query.getSort());
    }
}