package com.inttra.mercury.manage.geography.persistence;

import com.inttra.mercury.converter.JsonToContractTypeHandler;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;

public class GeographyStagingDetailTypeHandler extends JsonToContractTypeHandler<GeographyStagingDetail> {
    /**
     * Implements the class type
     *
     * @return
     */
    @Override
    public Class<GeographyStagingDetail> getType() {
        return GeographyStagingDetail.class;
    }
}
