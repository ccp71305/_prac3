package com.inttra.mercury.txtracking.report;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Search;
import io.searchbox.core.SearchScroll;
import io.searchbox.params.Parameters;

import jakarta.inject.Inject;
import java.io.IOException;
import java.util.List;

public class TxElasticSearchService {
    private final JestClient client;

    @Inject
    public TxElasticSearchService(JestClient client) {
        this.client = client;
    }

    public String execute(String index, String type, String query, List<String> headings) {
        Search search = new Search.Builder(query)
                .addIndex(index)
                .addType(type)
                .setParameter(Parameters.SIZE, 10000)
                .setParameter(Parameters.SCROLL, "1m")
                .build();
        StringBuilder content = new StringBuilder();
        try {
            JestResult result = client.execute(search);
            String scrollId = result.getJsonObject().get("_scroll_id").getAsString();
            JsonObject hits = result.getJsonObject().getAsJsonObject("hits");


            for (String heading : headings) {
                content.append(heading).append(",");
            }
            content.append("\n");

            JsonElement hitsElement = hits.get("hits");
            JsonArray array = hitsElement.getAsJsonArray();
            buildLine(content, array, headings);
            while (array != null && array.size() > 0) {
                SearchScroll scroll = new SearchScroll.Builder(scrollId, "1m").build();
                result = client.execute(scroll);
                hits = result.getJsonObject().getAsJsonObject("hits");
                if (hits != null) {
                    hitsElement = hits.get("hits");
                    array = hitsElement.getAsJsonArray();
                    if (array != null && array.size() > 0) {
                        scrollId = result.getJsonObject().get("_scroll_id").getAsString();
                        buildLine(content, array, headings);
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error while invoking Elastic Search", e);
        }
        return content.toString();
    }

    private void buildLine(StringBuilder content, JsonArray lines, List<String> columnHeadings) {
        for (int i = 0; i < lines.size(); i++) {
            JsonObject object = ((JsonObject) lines.get(i)).get("_source").getAsJsonObject();
            for (String columnHeading : columnHeadings) {
                JsonElement value = object.get(columnHeading);
                if (value != null)
                    content.append(value.toString().replaceAll(",", "|")).append(",");
                else
                    content.append("-,");
            }
            content.append("\n");
        }
    }
}
