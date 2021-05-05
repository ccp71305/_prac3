package com.inttra.mercury.sso.common.services;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.sso.common.model.UrlDetail;
import com.inttra.mercury.sso.common.persistence.UrlDetailDao;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class UrlMappingMaintenanceService {
    private UrlDetailDao urlDetailDao;

    @Inject
    public UrlMappingMaintenanceService(UrlDetailDao urlDetailDao) {
        this.urlDetailDao = urlDetailDao;
    }

    public List<UrlDetail> getUrlMappingByComponent(String component) {
        return urlDetailDao.getUrlMappingByComponent(component);
    }

    public UrlDetail getUrlMappingById(int id) {
        return urlDetailDao.getUrlMappingById(id);
    }

    public UrlDetail addUrlMapping(InttraPrincipal inttraPrincipal, UrlDetail urlDetail) {
        if(urlDetail == null) {
            throw new IllegalArgumentException("UrlDetail cannot be null");
        }
        urlDetail.setCreatedBy(inttraPrincipal.getName());
        urlDetail.setLastModifiedBy(inttraPrincipal.getName());
        return urlDetailDao.insertUrlMapping(urlDetail);
    }

    public UrlDetail updateUrlMapping(InttraPrincipal inttraPrincipal, UrlDetail urlDetail) {
        if(urlDetail == null) {
            throw new IllegalArgumentException("UrlDetail cannot be null");
        }
        urlDetail.setLastModifiedBy(inttraPrincipal.getName());
        return urlDetailDao.updateUrlMapping(urlDetail);
    }

    public void deleteUrlMapping(int id) {
        urlDetailDao.deleteUrlMapping(id);
    }
}
