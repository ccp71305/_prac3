package com.inttra.mercury.booking.elasticsearch;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class UpdateByQueryTest {
    @Test
    public void getScriptReturnsNullWhenScriptIsNotSet() {
        UpdateByQuery updateByQuery = new UpdateByQuery();
        Assertions.assertNull(updateByQuery.getScript());
    }

    @Test
    public void getQueryReturnsNullWhenQueryIsNotSet() {
        UpdateByQuery updateByQuery = new UpdateByQuery();
        Assertions.assertNull(updateByQuery.getQuery());
    }

    @Test
    public void setScriptUpdatesScriptSuccessfully() {
        UpdateByQuery updateByQuery = new UpdateByQuery();
        Script script = new Script("test-script");
        updateByQuery.setScript(script);
        Assertions.assertEquals(script, updateByQuery.getScript());
    }

    @Test
    public void setQueryUpdatesQuerySuccessfully() {
        UpdateByQuery updateByQuery = new UpdateByQuery();
        CompositeQuery query = new CompositeQuery();
        updateByQuery.setQuery(query);
        Assertions.assertEquals(query, updateByQuery.getQuery());
    }

    @Test
    public void setScriptAllowsNullValue() {
        UpdateByQuery updateByQuery = new UpdateByQuery();
        updateByQuery.setScript(null);
        Assertions.assertNull(updateByQuery.getScript());
    }

    @Test
    public void setQueryAllowsNullValue() {
        UpdateByQuery updateByQuery = new UpdateByQuery();
        updateByQuery.setQuery(null);
        Assertions.assertNull(updateByQuery.getQuery());
    }
}
