package com.inttra.mercury.sso.common.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.sso.common.model.UrlDetail;
import com.inttra.mercury.sso.common.persistence.mapper.UrlDetailMapper;
import com.inttra.mercury.sso.common.persistence.mapper.UrlDetailMapperReadOnly;
import jakarta.ws.rs.NotFoundException;

import java.util.List;

public class UrlDetailDao {

    private UrlDetailMapperReadOnly urlDetailMapperReadOnly;
    private UrlDetailMapper urlDetailMapper;

    @Inject
    public UrlDetailDao(UrlDetailMapperReadOnly urlDetailMapperReadOnly, UrlDetailMapper urlDetailMapper) {
        this.urlDetailMapperReadOnly = urlDetailMapperReadOnly;
        this.urlDetailMapper = urlDetailMapper;
    }

    public List<UrlDetail> getAllUrlMappingDetails() {
        return urlDetailMapperReadOnly.getAllUrlMappingDetails();
    }

    public List<UrlDetail> getUrlMappingByComponent(String componentName) {
        return urlDetailMapperReadOnly.getUrlMappingByComponentName(componentName);
    }

    public UrlDetail getUrlMappingById(int id) {
        return urlDetailMapperReadOnly.getUrlMappingById(id);
    }

    public UrlDetail insertUrlMapping(UrlDetail urlDetail) {
        urlDetailMapper.insertUrlMapping(urlDetail);
        return urlDetailMapper.getUrlMappingById(urlDetail.getId());
    }

    public UrlDetail updateUrlMapping(UrlDetail urlDetail) {
        if(urlDetailMapper.getUrlMappingById(urlDetail.getId()) == null) {
            throw new NotFoundException("No Url mapping found for id: " + urlDetail.getId());
        }
        urlDetailMapper.updateUrlMapping(urlDetail);
        return urlDetailMapper.getUrlMappingById(urlDetail.getId());
    }

    public void deleteUrlMapping(int id) {
        if(urlDetailMapper.getUrlMappingById(id) == null) {
            throw new NotFoundException("No Url mapping found for id: " + id);
        }
        urlDetailMapper.deleteUrlMapping(id);
    }

}
