package com.inttra.mercury.model.dynamodb.builder.integrationprofile;

import com.amazonaws.services.dynamodbv2.document.AttributeUpdate;
import com.amazonaws.services.dynamodbv2.document.Item;
import com.amazonaws.services.dynamodbv2.document.spec.DeleteItemSpec;
import com.amazonaws.services.dynamodbv2.document.spec.GetItemSpec;
import com.amazonaws.services.dynamodbv2.document.spec.QuerySpec;
import com.amazonaws.services.dynamodbv2.document.spec.UpdateItemSpec;
import com.amazonaws.services.dynamodbv2.model.ReturnValue;
import com.google.common.base.CaseFormat;
import com.google.common.base.Strings;
import com.inttra.mercury.connectors.db.dynamodb.builder.AbstractDynamoDBItemBuilder;
import com.inttra.mercury.connectors.db.dynamodb.builder.IDynamoDBItemBuilder;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.text.ParseException;
import java.util.*;

/**
 * Build Items/ Objects of type Country for Marshall/ Unmarshall using the Amazon Dynamo DB Document API
 */
public class IntegrationProfileItemBuilder
        extends AbstractDynamoDBItemBuilder<IntegrationProfile>
        implements IDynamoDBItemBuilder<IntegrationProfile> {

    private static final String tableName = "IntegrationProfile";
// TODO: Test that reflection actually works.
    /**
     * {@inheritdoc}
     */
    @Override
    public Item buildItem(IntegrationProfile integrationProfile) {
        final Item item = new Item().withPrimaryKey("id", integrationProfile.getIntegrationProfileID());

        final Class<IntegrationProfile> theClass = IntegrationProfile.class;
        final Field[] fields = theClass.getFields();
        for (Field field: fields) {
            final String fieldName = field.getName();
            final Class fieldType = field.getType();
            final String getterName = "get" + CaseFormat.LOWER_CAMEL.to(CaseFormat.UPPER_CAMEL, fieldName);

            try {
                final Method method = theClass.getMethod(getterName);
                final Object result = method.invoke(integrationProfile);
                if (Objects.equals("version", fieldName)) {
                    populateItemWithString(item, "version", (result == null) ? null : result.toString());
                } else if (Double.class == fieldType) {
                    populateItemWithDouble(item, fieldName, (Double) result);
                } else if (String.class == fieldType) {
                    populateItemWithString(item, fieldName, (String) result);
                } else if (Date.class == fieldType) {
                    populateItemWithDate(item, fieldName, (Date) result);
                }
            } catch (NoSuchMethodException | InvocationTargetException | IllegalAccessException e) {
                e.printStackTrace();
            }
        }

        return item;
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public IntegrationProfile buildObject(Item item) throws ParseException {
        IntegrationProfile integrationProfile = new IntegrationProfile();
        if (item != null) {
            final Class<IntegrationProfile> theClass = IntegrationProfile.class;
            final Field[] fields = theClass.getFields();
            for (Field field : fields) {
                final String fieldName = field.getName();
                final Class fieldType = field.getType();
                final String setterName = "set" + CaseFormat.LOWER_CAMEL.to(CaseFormat.UPPER_CAMEL, fieldName);


                try {
                    final Method method = theClass.getMethod(setterName);
                    final String stringValue = item.getString(fieldName);
                    if (Objects.equals("version", fieldName)) {
                        method.invoke(integrationProfile, !Strings.isNullOrEmpty(stringValue) ? new Long(stringValue) : null);
                    } else if (Double.class == fieldType) {
                        method.invoke(integrationProfile, Strings.isNullOrEmpty(stringValue) ? null : new Double(stringValue));
                    } else if (String.class == fieldType) {
                        method.invoke(integrationProfile, stringValue);
                    } else if (Date.class == fieldType) {
                        method.invoke(integrationProfile, stringValue != null ? formatStringToDate(stringValue) : null);
                    }
                } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
                    e.printStackTrace();
                }
            }
        }
        return integrationProfile;
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public GetItemSpec buildGetItemSpec(IntegrationProfile integrationProfile) {
        GetItemSpec getItemSpec = null;
        if (integrationProfile.getIntegrationProfileID() != 0) {
            getItemSpec = new GetItemSpec().withPrimaryKey("id", integrationProfile.getIntegrationProfileID()).withConsistentRead(true);
        }
        return getItemSpec;
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public QuerySpec buildQuerySpec(IntegrationProfile integrationProfile, Map<String, String> queryCondition, Map<String, String> filterCondition) {
        // TODO: Handle filterCondition
        return getQuerySpec(queryCondition);
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public UpdateItemSpec buildUpdateItemSpec(IntegrationProfile integrationProfile) {
        UpdateItemSpec updateItemSpec = new UpdateItemSpec();

        updateItemSpec.withPrimaryKey("id", integrationProfile.getIntegrationProfileID());
        updateItemSpec.withReturnValues(ReturnValue.ALL_NEW);

        List<AttributeUpdate> attributeUpdates = new ArrayList<>();

        final Class<IntegrationProfile> theClass = IntegrationProfile.class;
        final Field[] fields = theClass.getFields();
        for (Field field: fields) {
            final String fieldName = field.getName();
            final Class fieldType = field.getType();
            final String getterName = "get" + CaseFormat.LOWER_CAMEL.to(CaseFormat.UPPER_CAMEL, fieldName);

            try {
                final Method method = theClass.getMethod(getterName);
                final Object result = method.invoke(integrationProfile);
                if (Long.class == fieldType) {
                    populateUpdateItemSpecWithLongAttribute(attributeUpdates, fieldName, (Long) result);
                } else if (Double.class == fieldType) {
                    populateUpdateItemSpecWithDoubleAttribute(attributeUpdates, fieldName, (Double) result);
                } else if (String.class == fieldType) {
                    populateUpdateItemSpecWithAttribute(attributeUpdates, fieldName, (String) result);
                } else if (Date.class == fieldType) {
                    populateUpdateItemSpecWithAttribute(attributeUpdates, fieldName, result.toString());
                }
            } catch (NoSuchMethodException | InvocationTargetException | IllegalAccessException e) {
                e.printStackTrace();
            }
        }

        updateItemSpec.withAttributeUpdate(attributeUpdates);
        return updateItemSpec;
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public UpdateItemSpec buildUpdateItemSpecIgnoreNulls(IntegrationProfile integrationProfile) {
        UpdateItemSpec updateItemSpec = new UpdateItemSpec();

        updateItemSpec.withPrimaryKey("id", integrationProfile.getIntegrationProfileID());
        updateItemSpec.withReturnValues(ReturnValue.ALL_NEW);

        List<AttributeUpdate> attributeUpdates = new ArrayList<AttributeUpdate>();

        final Class<IntegrationProfile> theClass = IntegrationProfile.class;
        final Field[] fields = theClass.getFields();
        for (Field field: fields) {
            final String fieldName = field.getName();
            final Class fieldType = field.getType();
            final String getterName = "get" + CaseFormat.LOWER_CAMEL.to(CaseFormat.UPPER_CAMEL, fieldName);

            try {
                final Method method = theClass.getMethod(getterName);
                final Object result = method.invoke(integrationProfile);
                if (Long.class == fieldType) {
                    populateUpdateItemSpecWithLongAttributeIgnoreNulls(attributeUpdates, fieldName, (Long) result);
                } else if (Double.class == fieldType) {
                    populateUpdateItemSpecWithDoubleAttributeIgnoreNulls(attributeUpdates, fieldName, (Double) result);
                } else if (String.class == fieldType) {
                    populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, fieldName, (String) result);
                } else if (Date.class == fieldType) {
                    populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, fieldName, result.toString());
                }
            } catch (NoSuchMethodException | InvocationTargetException | IllegalAccessException e) {
                e.printStackTrace();
            }
        }

        updateItemSpec.withAttributeUpdate(attributeUpdates);
        return updateItemSpec;
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public DeleteItemSpec buildDeleteItemSpec(IntegrationProfile integrationProfile) {
        DeleteItemSpec deleteItemSpec = new DeleteItemSpec().withPrimaryKey("id", integrationProfile.getIntegrationProfileID());
        return deleteItemSpec;
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public String getTableName() {
        return tableName;
    }
}
