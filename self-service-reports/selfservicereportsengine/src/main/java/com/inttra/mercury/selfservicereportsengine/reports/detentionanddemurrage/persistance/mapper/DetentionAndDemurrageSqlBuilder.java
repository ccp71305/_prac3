package com.inttra.mercury.selfservicereportsengine.reports.detentionanddemurrage.persistance.mapper;

import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.utils.DateUtils;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REDSHIFT_DATETIME_FORMAT;
import static com.inttra.mercury.selfservicereportsengine.reports.common.service.SqlBuilder.buildSqlQueryFromParams;

@Slf4j
public class DetentionAndDemurrageSqlBuilder {

    private static final String DnD_QUERY_PATH = "templates/sql/detention_demurrage/detention_demurrage.sql";



    public String buildDnDSqlQuery(RequestParameters requestParameters) {
        return null;
    }




}
