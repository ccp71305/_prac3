package com.inttra.mercury.cam.core.repository;

import com.inttra.mercury.cam.core.tenant.TenantContext;

public interface HeaderKeyFactory<T> {
    String createHeaderHashKey(TenantContext tenantContext, T entity);
}
