package com.inttra.mercury.subscriptions.model;

import com.inttra.mercury.dynamo.respository.id.WithDynamoHashKey;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.stream.Stream;

import static java.util.stream.Collectors.joining;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionId implements WithDynamoHashKey<String> {

    @NotNull
    private Integer inttraCompnayId;

    @NotNull
    private ModuleType moduleType;

    @NotNull
    private ContextCode contextCode;

    @Override
    public String getHashKey() {
        return Stream.of(inttraCompnayId, moduleType, contextCode)
            .map(s -> s == null ? "" : s.toString())
            .collect(joining(KEY_SPLITTER));
    }

    @Override
    public void setHashKey(String hashKey) {
        final String[] keys = hashKey.split("\\" + KEY_SPLITTER);
        this.setInttraCompnayId(Integer.valueOf(keys[0]));
        this.setModuleType(ModuleType.valueOf(keys[1]));
        this.setContextCode(ContextCode.valueOf(keys[2]));
    }
}
