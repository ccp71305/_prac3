package com.inttra.mercury.subscriptions.model;

import com.inttra.mercury.dynamo.respository.DynamoID;
import lombok.Data;

import java.util.List;

@Data
public class Subscription implements DynamoID<String> {

    private Integer inttraCompnayId;

    private ModuleType moduleType;

    private ContextCode contextCode;

    private List<Action> actions;

    @Override
    public String getHashKey() {
        return this.getInttraCompnayId() + "_" + this.getModuleType();
    }

    @Override
    public String getRangeKey() {
        return this.getContextCode().toString();
    }
}
