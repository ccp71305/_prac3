package com.inttra.mercury.packagetype.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.model.Status;
import com.inttra.mercury.packagetype.model.DGSPackageType;
import com.inttra.mercury.packagetype.model.PackageType;
import com.inttra.mercury.packagetype.persistence.mapper.aurora.DGSPackageTypeMapper;
import com.inttra.mercury.packagetype.persistence.mapper.aurora.PackageTypeMapper;

import java.util.Date;
import java.util.List;

public class PackageTypeDao {

    @Inject
    private PackageTypeMapper mapper;

    @Inject
    private DGSPackageTypeMapper dgsPackageTypeMapper;

    public List<PackageType> getPackageTypes(String standardName, String shortName, String edifactCode, String x12Code, String xmlCode, Status statusCode) {
        return mapper.selectPackageTypes(PackageType.builder().standardName(standardName).shortName(shortName).edifactCode(edifactCode).x12Code(x12Code).xmlCode(xmlCode).statusCode(   statusCode).build());
    }

    public List<DGSPackageType> geAllOuterPackageTypes() {
        return dgsPackageTypeMapper.selectAllOuterPackageTypes();
    }

    public List<DGSPackageType> getDGSPackageTypes(String standardName, String shortName,
                                                   String imoCode, String type, String edifactCode, String x12Code,
                                                   String xmlCode, Status statusCode) {
        DGSPackageType dgsPackageType =
                DGSPackageType.DGSPackageTypeBuilder().standardName(standardName).shortName(shortName)
                        .edifactCode(edifactCode).x12Code(x12Code).xmlCode(xmlCode).statusCode(statusCode)
                        .imoCode(imoCode).type(type).build();
        return dgsPackageTypeMapper.selectDGSPackageTypes(dgsPackageType);
    }

    public List<DGSPackageType> geAllInnerPackageTypes() {
        return dgsPackageTypeMapper.selectAllInnerPackageTypes();
    }
}
