package com.inttra.mercury.subscriptions.model;

import com.inttra.mercury.dynamo.respository.id.DynamoCompositeId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.stream.Stream;

import static java.util.stream.Collectors.joining;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionId implements DynamoCompositeId<String> {

    @NotNull
    private Integer inttraCompnayId;

    @NotNull
    private ModuleType moduleType;

    @NotNull
    private ContextCode contextCode;

    private TargetType targetType;

    @Override
    public String getHashKey() {
        return Stream.of(inttraCompnayId, moduleType)
            .map(s -> s == null ? "" : s.toString())
            .collect(joining(KEY_SPLITTER));
    }

    @Override
    public void setHashKey(String hashKey) {
        final String[] keys = hashKey.split("\\" + KEY_SPLITTER);
        this.setInttraCompnayId(Integer.valueOf(keys[0]));
        this.setModuleType(ModuleType.valueOf(keys[1]));
    }

    @Override
    public String getSortKey() {
        return Stream.of(SORT_KEY_PREFIX, contextCode, targetType)
            .map(s -> s == null ? "" : s.toString())
            .collect(joining(KEY_SPLITTER));
    }

    @Override
    public void setSortKey(String sortKey) {
        final String[] keys = sortKey.split("\\" + KEY_SPLITTER);
        this.setContextCode(ContextCode.valueOf(keys[1]));
        this.setTargetType(TargetType.valueOf(keys[2]));
    }

    public String getContextCodeMatcher() {
        return SORT_KEY_PREFIX + KEY_SPLITTER + contextCode;
    }
}
