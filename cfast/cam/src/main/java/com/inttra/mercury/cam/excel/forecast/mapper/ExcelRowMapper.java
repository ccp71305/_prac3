package com.inttra.mercury.cam.excel.forecast.mapper;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.Result;

public interface ExcelRowMapper<T> {

    Result<T> map(ExcelRow row, ExcelRow headers, User user);
}
