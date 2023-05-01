package com.inttra.mercury.providers.common.model;

import com.inttra.mercury.converter.JsonToContractTypeHandler;

/**
 *
 */
public class ProviderRequestTypeHandler extends JsonToContractTypeHandler<ProviderRequest> {

    /**
     * Get the class type
     *
     * @return
     */
    @Override
    public Class<ProviderRequest> getType() {
        return ProviderRequest.class;
    }
}
