package com.inttra.mercury.model.aurora.builder.location;

import com.google.common.base.Strings;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisQueryBuilder;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.model.aurora.builder.AbstractGeoMyBatisQueryBuilder;
import com.inttra.mercury.model.location.Location;
import com.inttra.mercury.model.location.LocationFunction;
import com.inttra.mercury.model.location.LocationIdentifierType;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Generate MyBatis Query Parameters
 */
public class LocationMyBatisQueryBuilder extends AbstractGeoMyBatisQueryBuilder<Location> implements IMyBatisQueryBuilder<Location> {

    public static final String MAPPER_NAMESPACE = "com.inttra.mercury.model.location.LocationMapper.";

    // <select id="SelectLocation" from LocationMapper.xml (MyBatis Configuration)
    private static String SELECT_QUERY = MAPPER_NAMESPACE + "SelectLocation";

    // <insert id="InsertIntoLocation" from LocationMapper.xml (MyBatis Configuration)
    private static String INSERT_Location = MAPPER_NAMESPACE + "InsertIntoLocation";

    // <update id="UpdateLocation" from LocationMapper.xml (MyBatis Configuration)
    private static String UPDATE_Location = MAPPER_NAMESPACE + "UpdateLocation";

    // <update id="DeleteLocation" from LocationMapper.xml (MyBatis Configuration)
    private static String DELETE_Location = MAPPER_NAMESPACE + "DeleteLocation";


    /**
     * {@inheritDoc}
     */
    @Override
    public String getSelectByPrimaryKeyQuery() {
        return SELECT_QUERY;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getInsertQuery() { return INSERT_Location; }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getUpdateQuery() { return UPDATE_Location; }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDeleteQuery() { return DELETE_Location; }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getPrimaryKey(Location location) {
        return location.getId();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> getObjectMap(Location location) {
        HashMap<String, Object> objectMap = new HashMap<String, Object>();
        objectMap.put("id", location.getId());
        objectMap.put("standardName", location.getStandardName());
        objectMap.put("latitude", location.getLatitude());
        objectMap.put("longitude", location.getLongitude());
        objectMap.put("countryReference", location.getCountryReference());
        objectMap.put("subdivisionReference", location.getSubdivisionReference());
        objectMap.put("statusCode", location.getStatus());
        objectMap.put("statusDate", location.getStatusDateUtc());
        objectMap.put("statusBy", location.getStatusBy());
        objectMap.put("createdDate", location.getCreatedDateUtc());
        objectMap.put("createdBy", location.getCreatedBy());
        objectMap.put("lastModifiedDate", location.getLastModifiedDateUtc());
        objectMap.put("lastModifiedBy", location.getLastModifiedBy());

        final List<Identifier<LocationIdentifierType>> identifiers = location.getIdentifiers();
        final StringBuffer identifiersList = new StringBuffer("");

        if (identifiers != null) {
            for (Identifier identifier : identifiers) {
                final String identifierString = buildIdentifierString(identifier);

                if (identifiersList.length() > 0) {
                    identifiersList.append(",");
                }

                identifiersList.append(identifierString);

            }
        }

        final String akaList = buildAKAString(location.getAka());

        final List<LocationFunction> functions = location.getFunctions();
        final StringBuffer functionsList = new StringBuffer("");

        if (functions != null) {
            for (LocationFunction function : functions) {
                final StringBuffer functionString = new StringBuffer();
                if (!Strings.isNullOrEmpty(function.getId())) {
                    functionString.append(prepareField(function.getId()) + ",");
                    functionString.append(prepareField(function.getFunctionCode()) + ",");
                    functionString.append(prepareField(function.getCreatedDateUtc()) + ",");
                    functionString.append(prepareField(function.getCreatedBy()) + ",");
                    functionString.append(prepareField(function.getLastModifiedDateUtc()) + ",");
                    functionString.append(prepareField(function.getLastModifiedBy()));
                }

                if (functionsList.length() > 0) {
                    functionsList.append("," + functionString.toString());
                } else {
                    functionsList.append(functionString.toString());
                }
            }
        }

        objectMap.put("identifiers", Strings.isNullOrEmpty(identifiersList.toString()) ? null : identifiersList.toString());
        objectMap.put("aka", Strings.isNullOrEmpty(akaList) ? null: akaList);
        objectMap.put("functions", Strings.isNullOrEmpty(functionsList.toString()) ? null: functionsList.toString());
        return objectMap;
    }

}
