package com.inttra.mercury.geography.services;

import com.google.common.base.CharMatcher;
import com.google.common.base.Joiner;
import com.google.common.base.Splitter;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocationRequest;
import com.inttra.mercury.geography.persistence.PartnerCustomLocationDao;
import org.apache.commons.lang3.StringUtils;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Singleton
public class PartnerCustomLocationService {

    private final PartnerCustomLocationDao persistenceLayer;

    @Inject
    public PartnerCustomLocationService(PartnerCustomLocationDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
    }

    public PartnerCustomLocation addPartnerCustomLocation(PartnerCustomLocationRequest partnerCustomLocationRequest, String createdBy) {
        persistenceLayer.addPartnerCustomLocation(partnerCustomLocationRequest, createdBy);
        return persistenceLayer.getPartnerCustomLocationById(partnerCustomLocationRequest.getId());
    }

    public PartnerCustomLocation updatePartnerCustomLocation(PartnerCustomLocationRequest partnerCustomLocationRequest, String lastModifiedBy) throws IOException {
        persistenceLayer.updatePartnerCustomLocation(partnerCustomLocationRequest, lastModifiedBy);
        return persistenceLayer.getPartnerCustomLocationById(partnerCustomLocationRequest.getId());
    }

    public int deletePartnerCustomLocation(int id, String deletedBy) throws IOException {
        return persistenceLayer.deletePartnerCustomLocation(id, deletedBy);
    }

    public PartnerCustomLocation getPartnerCustomLocation(int id) throws IOException {
        return persistenceLayer.getPartnerCustomLocationById(id);
    }

    public List<CustomLocation> getAllCustomLocationsByInttraCompanyId(String inttraCompanyId) {
        return persistenceLayer.getAllCustomLocationsByInttraCompanyId(inttraCompanyId);
    }

    public CustomLocation getCustomLocation(String inttraCompanyIds, String unlocCode) {
        if(StringUtils.isBlank(inttraCompanyIds)) {
            throw new WebApplicationException("Query parameter inttraCompanyIds missing", Response.Status.BAD_REQUEST);
        }
        if(StringUtils.isBlank(unlocCode)) {
            throw new WebApplicationException("Query parameter unlocCode missing", Response.Status.BAD_REQUEST);
        }
        Splitter split = Splitter.on(CharMatcher.anyOf(",")).trimResults()
                .omitEmptyStrings();
        Joiner join = Joiner.on(",");
        inttraCompanyIds = "'"+join.join(split.split(inttraCompanyIds))+"'";
        return persistenceLayer.getCustomLocations(inttraCompanyIds, unlocCode);
    }

}
