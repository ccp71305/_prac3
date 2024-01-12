package com.inttra.mercury.audittrail.model;

import com.inttra.mercury.converter.JsonToContractTypeHandler;

public class EntityHandler extends JsonToContractTypeHandler<Object> {
    @Override
    public Class<Object> getType() {
        return Object.class;
    }
}
