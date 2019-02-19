package com.inttra.mercury.rates.api.application;

import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import org.apache.commons.lang3.StringUtils;

@Singleton
class ContainerTypeCodeRemover {

    void remove(CanonicalRate rate) {
        String pretifiedDescription = rate.getContainerTypeDescription().replace(
                " (" + rate.getContainerType() + ")", StringUtils.EMPTY);
        rate.setContainerTypeDescription(pretifiedDescription);
    }
}
