package com.inttra.mercury.webbl.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.webbl.model.WebBLProcessRequest;
import com.inttra.mercury.webbl.model.schema.BlCrossReferenceType;
import com.inttra.mercury.webbl.util.FileUtils;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class WebBLDao {

    @Inject
    WebBLMapper mapper;

    public List<WebBLProcessRequest> loadRetryRequests() {
        return mapper.getWebBLProcessRequests();
    }

    public void updateWebBLProcessRequests(List<WebBLProcessRequest> processRequests, String status) {
        mapper.updateWebBLProcessRequests(processRequests, status);
    }

    public Integer purgeWebBLProcessRequests() {
        return mapper.purgeWebBLProcessRequests();
    }

    public BlCrossReferenceType getBlCrossReferenceType(Integer blNumber) {
        BlCrossReferenceType crossReferenceType = null;
        if (blNumber != null) {
            try {
                String xmlPayLoad = mapper.getBlCrossReferenceType(blNumber);
                if (xmlPayLoad != null && !xmlPayLoad.isEmpty()) {
                    crossReferenceType =  FileUtils.unmarshalBlCrossReferenceType(xmlPayLoad);
                }
            } catch (Exception e) {
               log.error("Error while unmarshalling BlCrossReferenceType for BL Number: {}", blNumber, e);
            }
        }
        return crossReferenceType;
    }
}
