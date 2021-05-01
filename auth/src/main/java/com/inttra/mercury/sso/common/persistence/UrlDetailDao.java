package com.inttra.mercury.sso.common.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.sso.common.model.UrlDetail;
import com.inttra.mercury.sso.common.persistence.mapper.UrlDetailMapperReadOnly;

import java.util.List;

public class UrlDetailDao {

    private UrlDetailMapperReadOnly urlDetailMapperReadOnly;

    @Inject
    public UrlDetailDao(UrlDetailMapperReadOnly urlDetailMapperReadOnly) {
        this.urlDetailMapperReadOnly = urlDetailMapperReadOnly;
    }

    public List<UrlDetail> getAllUrlMappingDetails() {
        return urlDetailMapperReadOnly.getAllUrlMappingDetails();
    }

}
