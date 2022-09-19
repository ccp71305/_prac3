package com.inttra.mercury.dgs.service;

import com.inttra.mercury.dgs.model.DGSDetails;
import com.inttra.mercury.dgs.model.DGSLookUps;
import com.inttra.mercury.dgs.persistence.DGSDao;

import com.google.inject.Inject;
import com.inttra.mercury.packagetype.persistence.PackageTypeDao;

import java.util.List;

public class DGSService {
    private final DGSDao dgsDao;
    private final PackageTypeDao packageTypeDao;
    
    @Inject
    public DGSService(DGSDao dgsDao, PackageTypeDao packageTypeDao){
        this.dgsDao = dgsDao;
        this.packageTypeDao = packageTypeDao;
    }
    
    public List<DGSDetails> searchDGS(String input) {
        return dgsDao.searchDGS(input);
    }

    public DGSDetails getDGSByUndgNumberAndVariant(String undg, String variant) {
        DGSDetails details = dgsDao.getDGSByUndgNumberAndVariant(undg, variant);
        if (details != null) {
            DGSLookUps dgsLookUps = DGSLookUps.builder().build();
            dgsLookUps.setInnerPackages(packageTypeDao.geAllInnerPackageTypes());
            dgsLookUps.setOuterPackages(packageTypeDao.geAllOuterPackageTypes());
            details.setDgsLookUps(dgsLookUps);
        }
        return details;
    }
}
