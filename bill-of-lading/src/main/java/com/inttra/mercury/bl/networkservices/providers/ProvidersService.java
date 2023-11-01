package com.inttra.mercury.bl.networkservices.providers;

import com.inttra.mercury.bl.networkservices.providers.model.ProviderInvocation;

import java.util.List;

public interface ProvidersService {

    List<ProviderInvocation> getProviderInvocations(Integer inttraCompanyId);

}
