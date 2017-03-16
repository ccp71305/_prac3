package com.inttra.mercury.model.aurora.builder;

import com.google.common.base.Strings;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisQueryBuilder;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Generate MyBatis Query Parameters
 */
public abstract class AbstractGeoMyBatisQueryBuilder<T> implements IMyBatisQueryBuilder<T> {

    public static final String DateFormat = "yyyy-MM-dd HH:mm:ss";

    protected String prepareField(String field) {
        //TODO: SP Formatting requirement
        return (Strings.isNullOrEmpty(field)) ? field : field;
    }

    protected String prepareField(Date field) {
        //TODO: fix date formatting to and from Stored Proc
        return (field == null) ? "1900-01-01 00:00:00" : new SimpleDateFormat(DateFormat).format(field);
    }

    protected String prepareField(Enum field) {
        return (field == null) ? "" : field.toString();
    }

    protected String prepareField(Boolean field) {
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

    protected String buildAKAString(List<Aka> akas) {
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
        return akaList.toString();
    }


    protected String buildIdentifierString(Identifier identifier) {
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
        return identifierString.toString();
    }

}
