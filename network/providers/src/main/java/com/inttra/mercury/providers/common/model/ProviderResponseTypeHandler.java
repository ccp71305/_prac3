package com.inttra.mercury.providers.common.model;

import com.inttra.mercury.converter.JsonToContractTypeHandler;

/**
 * JsonToContractTypeHandler has all the relevant implementation.
 * No additional implementation is required here.
 */
public class ProviderResponseTypeHandler extends JsonToContractTypeHandler<ProviderResponse> {

    /**
     * get the class type
     *
     * @return
     */
    @Override
    public Class<ProviderResponse> getType() {
        return ProviderResponse.class;
    }
}
