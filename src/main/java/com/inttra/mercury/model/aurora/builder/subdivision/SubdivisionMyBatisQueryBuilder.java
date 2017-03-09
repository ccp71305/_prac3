package com.inttra.mercury.model.aurora.builder.subdivision;

import com.google.common.base.Strings;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisQueryBuilder;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.model.country.Country;
import com.inttra.mercury.model.country.CountryIdentifierType;
import com.inttra.mercury.model.subdivision.Subdivision;
import com.inttra.mercury.model.subdivision.SubdivisionIdentifierType;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Generate MyBatis Query Parameters
 */
public class SubdivisionMyBatisQueryBuilder implements IMyBatisQueryBuilder<Subdivision> {

    //TODO: Extract namespace out separately

    public static final String MAPPER_NAMESPACE = "com.inttra.mercury.model.subdivision.SubdivisionMapper.";

    // <select id="SelectSubdivision" from SubdivisionMapper.xml (MyBatis Configuration)
    private static String SELECT_QUERY = MAPPER_NAMESPACE + "SelectSubdivision";

    // <insert id="InsertIntoNetworkParticipant" from NetworkMapper.xml (MyBatis Configuration)
    private static String INSERT_INTO_Country = MAPPER_NAMESPACE + "InsertIntoSubdivision";

    // <update id="UpdateNetworkParticipant" from NetworkMapper.xml (MyBatis Configuration)
    private static String UPDATE_Country = MAPPER_NAMESPACE + "UpdateSubdivision";

    // <update id="UpdateNetworkParticipant" from NetworkMapper.xml (MyBatis Configuration)
    private static String DELETE_Country = MAPPER_NAMESPACE + "DeleteSubdivision";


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
    public String getPrimaryKey(Subdivision subdivision) {
        return subdivision.getId();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> getObjectMap(Subdivision subdivision) {
        HashMap<String, Object> objectMap = new HashMap<String, Object>();
        objectMap.put("id", subdivision.getId());
        objectMap.put("standardName", subdivision.getStandardName());
        objectMap.put("latitude", subdivision.getLatitude());
        objectMap.put("longitude", subdivision.getLongitude());
        objectMap.put("countryReference", subdivision.getCountryReference());
        objectMap.put("statusCode", subdivision.getStatus());
        objectMap.put("statusDate", subdivision.getStatusDateUtc());
        objectMap.put("statusBy", subdivision.getStatusBy());
        objectMap.put("createdDate", subdivision.getCreatedDateUtc());
        objectMap.put("createdBy", subdivision.getCreatedBy());
        objectMap.put("lastModifiedDate", subdivision.getLastModifiedDateUtc());
        objectMap.put("lastModifiedBy", subdivision.getLastModifiedBy());

        final List<Identifier<SubdivisionIdentifierType>> identifiers = subdivision.getIdentifiers();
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

        final List<Aka> akas = subdivision.getAka();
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

        objectMap.put("identifiers", Strings.isNullOrEmpty(identifiersList.toString()) ? null : identifiersList.toString());
        objectMap.put("aka", Strings.isNullOrEmpty(akaList.toString()) ? null: akaList.toString());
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
