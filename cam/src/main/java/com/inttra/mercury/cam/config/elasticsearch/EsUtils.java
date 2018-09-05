package com.inttra.mercury.cam.config.elasticsearch;

import com.google.common.base.Charsets;
import com.google.common.collect.ImmutableMap;
import com.google.common.io.Resources;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.searchbox.action.GenericResultAbstractAction;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.indices.CreateIndex;
import io.searchbox.indices.aliases.AddAliasMapping;
import io.searchbox.indices.aliases.GetAliases;
import io.searchbox.indices.aliases.ModifyAliases;
import io.searchbox.indices.aliases.RemoveAliasMapping;
import io.searchbox.indices.mapping.PutMapping;
import io.searchbox.indices.reindex.Reindex;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.common.settings.Settings;
import org.elasticsearch.common.xcontent.XContentType;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

@Slf4j
public class EsUtils {

    public static final String ALIASES = "aliases";

    public static void createIndex(JestClient jestClient, String indexName, String settings) throws IOException {
        log.info("Creating index " + indexName);
        CreateIndex createIndex = new CreateIndex.Builder(indexName)
                .settings(Settings.builder()
                        .loadFromSource(settings, XContentType.JSON)
                        .build().getAsMap())
                .build();
        jestExecute(jestClient, createIndex);
        log.info("Index created: " + indexName);
    }

    public static void putIndexMapping(JestClient jestClient, String indexName, String indexType, String mapping) {
        log.info("Create mapping for " + indexName + "/" + indexType);
        PutMapping putMapping = new PutMapping.Builder(indexName, indexType, mapping).build();
        jestExecute(jestClient, putMapping);
        log.info("Mapping created for " + indexName + "/" + indexType);
    }

    public static void addAlias(JestClient jestClient, String indexName, String aliasName) {
        log.info("Adding alias: " + aliasName + " -> " + indexName);
        AddAliasMapping addAliasCommand = new AddAliasMapping.Builder(indexName, aliasName).build();
        ModifyAliases modifyAliases = new ModifyAliases.Builder(addAliasCommand).build();
        jestExecute(jestClient, modifyAliases);
        log.info("Added alias - done.");
    }

    public static String pickFreeIndexName(JestClient jestClient, String indexName) {
        int version = 1;
        String freeName = indexName;
        while (indexExists(jestClient, freeName)) {
            freeName = indexName + "-" + version;
            version++;
        }
        return freeName;
    }

    public static void reindexAsync(JestClient jestClient, String sourceIndex, String destIndex) {
        log.info("Reindexing " + sourceIndex + " -> " + destIndex);
        ImmutableMap<String, Object> source = ImmutableMap.of("index", sourceIndex);
        ImmutableMap<String, Object> dest = ImmutableMap.of("index", destIndex);
        Reindex reindex1 = new Reindex.Builder(source, dest)
                .waitForCompletion(false)
                .build();
        jestExecute(jestClient, reindex1);
        log.info("Done reindexing " + sourceIndex + " -> " + destIndex);
    }

    public static void swapAliases(JestClient jestClient, String aliasName, String currentIndex, String newIndex) {
        log.info("Swapping indexes:");
        log.info("Before: " + aliasName + " -> " + currentIndex);
        log.info("Making: " + aliasName + " -> " + newIndex);
        ModifyAliases modifyAliases = new ModifyAliases.Builder(
                new RemoveAliasMapping.Builder(currentIndex, aliasName).build()
        ).addAlias(
                new AddAliasMapping.Builder(newIndex, aliasName).build()
        ).build();
        jestExecute(jestClient, modifyAliases);
        log.info("Done swapping");
    }

    public static boolean indexExists(JestClient jestClient, String indexName) {
        GetAliases getAliases = new GetAliases.Builder().build();
        JestResult result = jestExecute(jestClient, getAliases);
        JsonObject index = result.getJsonObject().getAsJsonObject(indexName);
        log.info("Index " + indexName + " exists: " + (index != null));
        return index != null;
    }

    public static Optional<String> getIndexByAlias(JestClient jestClient, String indexAlias) {
        GetAliases getAliases = new GetAliases.Builder().build();
        JestResult result = jestExecute(jestClient, getAliases);
        for (Map.Entry<String, JsonElement> entry : result.getJsonObject().entrySet()) {
            String indexName = entry.getKey();
            JsonObject aliases = entry.getValue().getAsJsonObject()
                    .getAsJsonObject(ALIASES);
            if (aliases != null && aliases.getAsJsonObject(indexAlias) != null) {
                log.info("Alias exists: " + indexAlias + " -> " + indexName);
                return Optional.of(indexName);
            }
        }
        return Optional.empty();
    }

    private static JestResult jestExecute(JestClient jestClient, GenericResultAbstractAction action) {
        try {
            JestResult execute = jestClient.execute(action);
            if (!execute.isSucceeded()) {
                throw new RuntimeException("Jest op is not successful: " + execute.getErrorMessage());
            }
            return execute;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static String readFromFile(String file) {
        try {
            return Resources.toString(Resources.getResource(file), Charsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
