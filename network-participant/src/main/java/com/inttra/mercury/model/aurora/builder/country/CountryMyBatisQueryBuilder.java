package com.inttra.mercury.model.aurora.builder.country;

import com.google.common.base.Strings;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisQueryBuilder;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.model.aurora.builder.AbstractGeoMyBatisQueryBuilder;
import com.inttra.mercury.model.country.Country;
import com.inttra.mercury.model.country.CountryIdentifierType;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Generate MyBatis Query Parameters
 */
public class CountryMyBatisQueryBuilder extends AbstractGeoMyBatisQueryBuilder<Country> implements IMyBatisQueryBuilder<Country> {

    // TODO: Cut a base class to carve out generic code for country, location, subdivision

    public static final String DateFormat = "yyyy-MM-dd HH:mm:ss";

    public static final String MAPPER_NAMESPACE = "com.inttra.mercury.model.country.CountryMapper.";

    // <select id="SelectCountry" from CountryMapper.xml (MyBatis Configuration)
    private static String SELECT_QUERY = MAPPER_NAMESPACE + "SelectCountry";

    // <insert id="InsertIntoCountry" from CountryMapper.xml (MyBatis Configuration)
    private static String INSERT_Country = MAPPER_NAMESPACE + "InsertIntoCountry";

    // <update id="UpdateCountry" from CountryMapper.xml (MyBatis Configuration)
    private static String UPDATE_Country = MAPPER_NAMESPACE + "UpdateCountry";

    // <update id="DeleteCountry" from CountryMapper.xml (MyBatis Configuration)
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
    public String getInsertQuery() { return INSERT_Country; }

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
                final String identifierString = buildIdentifierString(identifier);

                if (identifiersList.length() > 0) {
                    identifiersList.append(",");
                }

                identifiersList.append(identifierString);

            }
        }

        final String akaList = buildAKAString(country.getAka());

        objectMap.put("identifiers", Strings.isNullOrEmpty(identifiersList.toString()) ? null : identifiersList.toString());
        objectMap.put("aka", Strings.isNullOrEmpty(akaList) ? null: akaList);
        return objectMap;
    }




}
