package com.inttra.mercury.model.aurora.builder.location;

import com.google.common.base.Strings;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisQueryBuilder;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.model.location.Location;
import com.inttra.mercury.model.location.LocationFunction;
import com.inttra.mercury.model.location.LocationIdentifierType;
import com.inttra.mercury.model.subdivision.Subdivision;
import com.inttra.mercury.model.subdivision.SubdivisionIdentifierType;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Generate MyBatis Query Parameters
 */
public class LocationMyBatisQueryBuilder implements IMyBatisQueryBuilder<Location> {

    public static final String MAPPER_NAMESPACE = "com.inttra.mercury.model.location.LocationMapper.";

    // <select id="SelectLocation" from LocationMapper.xml (MyBatis Configuration)
    private static String SELECT_QUERY = MAPPER_NAMESPACE + "SelectLocation";

    // <insert id="InsertIntoLocation" from LocationMapper.xml (MyBatis Configuration)
    private static String INSERT_INTO_Country = MAPPER_NAMESPACE + "InsertIntoLocation";

    // <update id="UpdateLocation" from LocationMapper.xml (MyBatis Configuration)
    private static String UPDATE_Country = MAPPER_NAMESPACE + "UpdateLocation";

    // <update id="DeleteLocation" from LocationMapper.xml (MyBatis Configuration)
    private static String DELETE_Country = MAPPER_NAMESPACE + "DeleteLocation";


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
    public String getInsertQuery() { return INSERT_INTO_Country; }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getUpdateQuery() { return UPDATE_Country; }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDeleteQuery() { return DELETE_Country; }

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
                final StringBuffer identifierString = new StringBuffer();
                if (!Strings.isNullOrEmpty(identifier.getId())) {
                    identifierString.append(prepareField(identifier.getId()) + ",");
                    identifierString.append(prepareField(identifier.getType()) + ",");
                    identifierString.append(prepareField(identifier.getValue()) + ",");
                    identifierString.append(prepareField(identifier.getEffectiveFromUtc()) + ",");
                    identifierString.append(prepareField(identifier.getEffectiveUntilUtc()) + ",");
                    identifierString.append(prepareField(identifier.getCreatedDateUtc()) + ",");
                    identifierString.append(prepareField(identifier.getCreatedBy()) + ",");
                    identifierString.append(prepareField(identifier.getLastModifiedDateUtc()) + ",");
                    identifierString.append(prepareField(identifier.getLastModifiedBy()));
                }

                System.out.println(identifierString.toString());

                if (identifiersList.length() > 0) {
                    identifiersList.append("," + identifierString.toString());
                } else {
                    identifiersList.append(identifierString.toString());
                }
            }
        }

        final List<Aka> akas = location.getAka();
        final StringBuffer akaList = new StringBuffer("");

        if (akas != null) {
            for (Aka aka : akas) {
                final StringBuffer akaString = new StringBuffer();
                if (!Strings.isNullOrEmpty(aka.getId())) {
                    akaString.append(prepareField(aka.getId()) + ",");
                    akaString.append(prepareField(aka.getValue()) + ",");
                    akaString.append(prepareField(aka.isActive()) + ",");
                    akaString.append(prepareField(aka.getCreatedDateUtc()) + ",");
                    akaString.append(prepareField(aka.getCreatedBy()) + ",");
                    akaString.append(prepareField(aka.getLastModifiedDateUtc()) + ",");
                    akaString.append(prepareField(aka.getLastModifiedBy()));
                }

                if (akaList.length() > 0) {
                    akaList.append("," + akaString.toString());
                } else {
                    akaList.append(akaString.toString());
                }
            }
        }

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
        objectMap.put("aka", Strings.isNullOrEmpty(akaList.toString()) ? null: akaList.toString());
        objectMap.put("functions", Strings.isNullOrEmpty(functionsList.toString()) ? null: functionsList.toString());
        return objectMap;
    }

    private String prepareField(String field) {
        return (Strings.isNullOrEmpty(field)) ? field : field;
    }

    private String prepareField(Date field) {
        return (field == null) ? "1900-01-01 00:00:00" : field.toString();
    }

    private String prepareField(Enum field) {
        return (field == null) ? (new Date()).toString() : field.toString();
    }

    private String prepareField(Boolean field) {
        if (field == null) {
            return null;
        } else {
            if (field) {
                return "1";
            } else {
                return "0";
            }
        }
    }

}
