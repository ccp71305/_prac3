package com.inttra.mercury.model.aurora.builder.country;

import com.google.common.base.Strings;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisQueryBuilder;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.model.country.Country;
import com.inttra.mercury.model.country.CountryIdentifierType;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Generate MyBatis Query Parameters
 */
public class CountryMyBatisQueryBuilder implements IMyBatisQueryBuilder<Country> {

    //TODO: Extract namespace out separately

    public static final String MAPPER_NAMESPACE = "com.inttra.mercury.model.country.CountryMapper.";

    // <select id="SelectNetworkParticipantById" from NetworkMapper.xml (MyBatis Configuration)
    private static String SELECT_QUERY = MAPPER_NAMESPACE + "SelectCountry";

    // <insert id="InsertIntoNetworkParticipant" from NetworkMapper.xml (MyBatis Configuration)
    private static String INSERT_INTO_Country = MAPPER_NAMESPACE + "InsertIntoCountry";

    // <update id="UpdateNetworkParticipant" from NetworkMapper.xml (MyBatis Configuration)
    private static String UPDATE_Country = MAPPER_NAMESPACE + "UpdateCountry";

    // <update id="UpdateNetworkParticipant" from NetworkMapper.xml (MyBatis Configuration)
    private static String DELETE_Country = MAPPER_NAMESPACE + "DeleteCountry";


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
    public String getPrimaryKey(Country country) {
        return country.getId();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> getObjectMap(Country country) {
        HashMap<String, Object> objectMap = new HashMap<String, Object>();
        objectMap.put("id", country.getId());
        objectMap.put("standardName", country.getStandardName());
        objectMap.put("latitude", country.getLatitude());
        objectMap.put("longitude", country.getLongitude());
        objectMap.put("statusCode", country.getStatus());
        objectMap.put("statusDate", country.getStatusDateUtc());
        objectMap.put("statusBy", country.getStatusBy());
        objectMap.put("createdDate", country.getCreatedDateUtc());
        objectMap.put("createdBy", country.getCreatedBy());
        objectMap.put("lastModifiedDate", country.getLastModifiedDateUtc());
        objectMap.put("lastModifiedBy", country.getLastModifiedBy());

        final List<Identifier<CountryIdentifierType>> identifiers = country.getIdentifiers();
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

        final List<Aka> akas = country.getAka();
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
