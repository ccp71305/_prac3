package com.inttra.mercury.cam.supply.service;

import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.excel.ExcelWorkbook;
import com.inttra.mercury.cam.excel.ImportResult;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Singleton
public class SupplyImportService {

    public ImportResult importSupplies(ExcelWorkbook workbook, User user) {
        Map<Integer, List<String>> rowErrors = new HashMap<>();
        //TODO: implement actual import
        return new ImportResult(workbook.getUniqueId(), rowErrors);
    }
}
