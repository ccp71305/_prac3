package com.inttra.mercury.cam.excel.forecast.mapper;

import com.inttra.atlantida.helper.Result;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.excel.ExcelRow;

public interface ExcelRowMapper<T> {

    Result<T> map(ExcelRow row, ExcelRow headers, TenantContext tenantContext);
}
