package com.inttra.mercury.subscriptions.model;

import com.inttra.mercury.dynamo.respository.DynamoCompositeId;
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
        return Stream.of(inttraCompnayId.toString(), moduleType.toString())
            .map(s -> s == null ? "" : s)
            .collect(joining(keySplitter));
    }

    @Override
    public void setHashKey(String hashKey) {
        final String[] keys = hashKey.split("\\" + keySplitter);
        this.setInttraCompnayId(Integer.valueOf(keys[0]));
        this.setModuleType(ModuleType.valueOf(keys[1]));
    }

    @Override
    public String getSortKey() {
        return Stream.of(contextCode.toString(), targetType.toString())
            .map(s -> s == null ? "" : s)
            .collect(joining(keySplitter));
    }

    @Override
    public void setSortKey(String sortKey) {
        final String[] keys = sortKey.split("\\" + keySplitter);
        this.setContextCode(ContextCode.valueOf(keys[0]));
        this.setTargetType(TargetType.valueOf(keys[1]));
    }
}
