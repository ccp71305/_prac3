package com.inttra.mercury.packagetype.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.packagetype.model.PackageType;
import com.inttra.mercury.packagetype.persistence.mapper.aurora.PackageTypeMapper;

import java.util.List;

public class PackageTypeDao {

    @Inject
    private PackageTypeMapper mapper;

    public List<PackageType> getAllPackageTypes() {
        return mapper.selectAll();
    }
}
