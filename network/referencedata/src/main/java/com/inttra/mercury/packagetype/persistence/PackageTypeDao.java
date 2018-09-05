package com.inttra.mercury.packagetype.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.model.Status;
import com.inttra.mercury.packagetype.model.PackageType;
import com.inttra.mercury.packagetype.persistence.mapper.aurora.PackageTypeMapper;

import java.util.List;

public class PackageTypeDao {

    @Inject
    private PackageTypeMapper mapper;

    public List<PackageType> getPackageTypes(String standardName, String shortName, String edifactCode, String x12Code, String xmlCode, Status statusCode) {
        return mapper.selectPackageTypes(PackageType.builder().standardName(standardName).shortName(shortName).edifactCode(edifactCode).x12Code(x12Code).xmlCode(xmlCode).statusCode(   statusCode).build());
    }
}
