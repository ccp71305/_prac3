package com.inttra.mercury.visibility.matcher.processor.elasticsearch;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Joiner;
import com.google.gson.JsonObject;
import io.searchbox.action.AbstractMultiIndexActionBuilder;
import io.searchbox.action.GenericResultAbstractAction;

/**
 * Copied code from ScrollSearch
 * Removed logic that uses GET method
 * Forcing POST method
 */
public class TransactionScrollSearch extends GenericResultAbstractAction {
    @VisibleForTesting
    static final int MAX_SCROLL_ID_LENGTH = 1900;
    private final String restMethodName;
    public static final String SCROLL_ID = "scroll_id";
    public static final String COMMA = ",";

    protected TransactionScrollSearch(Builder builder) {
        super(builder);
        this.restMethodName = "POST";
        JsonObject scrollObject = new JsonObject();
        scrollObject.addProperty(SCROLL_ID, builder.getScrollId());
        this.payload = scrollObject.toString();
        this.setURI(this.buildURI());
    }

    protected String buildURI() {
        return super.buildURI() + "/_search/scroll";
    }

    public String getRestMethodName() {
        return this.restMethodName;
    }

    public String getPathToResult() {
        return "hits/hits/_source";
    }

    public static class Builder extends AbstractMultiIndexActionBuilder<TransactionScrollSearch, Builder> {
        private final String scrollId;

        public Builder(String scrollId, String scroll) {
            this.scrollId = scrollId;
            if (scrollId.length() <= 1900) {
                this.setParameter(SCROLL_ID, scrollId);
            }

            this.setParameter("scroll", scroll);
        }

        public String getJoinedIndices() {
            return this.indexNames.size() > 0 ? Joiner.on(',').join(this.indexNames) : null;
        }

        public TransactionScrollSearch build() {
            return new TransactionScrollSearch(this);
        }

        public String getScrollId() {
            return this.scrollId;
        }
    }
}