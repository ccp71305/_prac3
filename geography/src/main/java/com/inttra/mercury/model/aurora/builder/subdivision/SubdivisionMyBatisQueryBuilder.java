package com.inttra.mercury.model.aurora.builder.subdivision;

import com.google.common.base.Strings;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisQueryBuilder;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.model.aurora.builder.AbstractGeoMyBatisQueryBuilder;
import com.inttra.mercury.model.subdivision.Subdivision;
import com.inttra.mercury.model.subdivision.SubdivisionIdentifierType;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Generate MyBatis Query Parameters
 */
public class SubdivisionMyBatisQueryBuilder extends AbstractGeoMyBatisQueryBuilder<Subdivision> implements IMyBatisQueryBuilder<Subdivision> {

    public static final String MAPPER_NAMESPACE = "com.inttra.mercury.model.subdivision.SubdivisionMapper.";

    // <select id="SelectSubdivision" from SubdivisionMapper.xml (MyBatis Configuration)
    private static String SELECT_QUERY = MAPPER_NAMESPACE + "SelectSubdivision";

    // <insert id="InsertIntoSubdivision" from SubdivisionMapper.xml (MyBatis Configuration)
    private static String INSERT_Subdivision = MAPPER_NAMESPACE + "InsertIntoSubdivision";

    // <upsert id="UpdateSubdivision" from SubdivisionMapper.xml (MyBatis Configuration)
    private static String UPDATE_Subdivision = MAPPER_NAMESPACE + "UpdateSubdivision";

    // <upsert id="DeleteSubdivision" from SubdivisionMapper.xml (MyBatis Configuration)
    private static String DELETE_Subdivision = MAPPER_NAMESPACE + "DeleteSubdivision";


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
    public String getInsertQuery() { return INSERT_Subdivision; }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getUpdateQuery() { return UPDATE_Subdivision; }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDeleteQuery() { return DELETE_Subdivision; }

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

                final String identifierString = buildIdentifierString(identifier);

                if (identifiersList.length() > 0) {
                    identifiersList.append(",");
                }

                identifiersList.append(identifierString);

            }
        }

        final String akaList = buildAKAString(subdivision.getAka());

        objectMap.put("identifiers", Strings.isNullOrEmpty(identifiersList.toString()) ? null : identifiersList.toString());
        objectMap.put("aka", Strings.isNullOrEmpty(akaList) ? null: akaList);
        return objectMap;
    }

}
