package com.inttra.mercury.dgs.service;

import com.inttra.mercury.dgs.model.DGSDetails;
import com.inttra.mercury.dgs.model.DGSLookUps;
import com.inttra.mercury.dgs.persistence.DGSDao;

import com.google.inject.Inject;
import com.inttra.mercury.packagetype.persistence.PackageTypeDao;

import java.util.List;

public class DGSService {
    private final DGSDao dgsDao;
    @Inject
    public DGSService(DGSDao dgsDao){
        this.dgsDao = dgsDao;
    }
    
    public List<DGSDetails> searchDGS(String input) {
        return dgsDao.searchDGS(input);
    }

    public DGSDetails getDGSByUndgNumberAndVariant(String undg, String variant) {
        return  dgsDao.getDGSByUndgNumberAndVariant(undg, variant);
    }

    public int updateActiveStatus(String imdg, String status) {
        return  dgsDao.updateStatus(imdg, status);
    }
}
