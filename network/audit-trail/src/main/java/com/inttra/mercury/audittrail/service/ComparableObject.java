package com.inttra.mercury.audittrail.service;

import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.model.CompareField;
import com.inttra.mercury.audittrail.model.Field;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.utils.NetworkObject;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.beans.PropertyDescriptor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public abstract class ComparableObject<T> extends NetworkObject<T> {

    private static final String NULL_STR = "EMPTY";

    /**
     * Validates this object using Jakarta Bean Validation.
     * @return Set of constraint violations, if any.
     */
    public Set<ConstraintViolation<T>> validate() {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        return validator.validate((T) this);
    }

    public abstract List<AuditTrail> getAuditTrailsOnUpdate(InttraPrincipal inttraPrincipal, T objectToCompare) throws IllegalAccessException;

    public abstract List<AuditTrail> getAuditTrailsOnCreation(InttraPrincipal inttraPrincipal) throws IllegalAccessException;

    public abstract List<AuditTrail> getAuditTrailsOnDeletion(InttraPrincipal inttraPrincipal) throws IllegalAccessException;

    /**
     * This method compares and generates field if OLD and new value are different
     * @param previousValue
     * @param newValue
     * @param fieldName
     * @param displayName
     * @return
     */
    protected Optional<Field> compareField(Object previousValue, Object newValue, String fieldName, String displayName) {
        String previousValueStr = getStrValue(previousValue);
        String newValueStr = getStrValue(newValue);

        if(!previousValueStr.equals(newValueStr)) {
            return Optional.of(Field.builder()
                    .displayName(displayName)
                    .name(fieldName)
                    .previousValue(previousValueStr)
                    .newValue(newValueStr)
                    .build());
        }
        return Optional.empty();
    }

    protected boolean compareField(Object valueOne, Object valueTwo) {
        String valueOneStr = getStrValue(valueOne);
        String valueTwoStr = getStrValue(valueTwo);
        return valueOneStr.equals(valueTwoStr);
    }

    protected String getStrValue(Object value) {
        if (value == null) {
            return NULL_STR;
        }

        if (value instanceof Collection) {
            return (String) ((Collection) value).stream()
                    .filter(Objects::nonNull)
                    .map(x -> x.toString())
                    .sorted()
                    .collect(Collectors.joining(", "));
        }
        return value.toString();
    }

    public List<Field> compare(T previousObject, T newObject, Class<T> objectClass){
        Objects.requireNonNull(objectClass);

        if(previousObject == null && newObject == null) {
            return Collections.emptyList();
        }

        List<Field> diffList = new ArrayList<>();

        if(previousObject == null && newObject != null) {
            // new object created
            diffList.add(Field.builder()
                    .name("Created")
                    .displayName("Created")
                    .build());
        }
        else if(previousObject != null && newObject == null) {
            // object Deleted
            diffList.add(Field.builder()
                    .name("Deleted")
                    .displayName("Deleted")
                    .build());
        }



        if(objectClass.getDeclaredFields() != null) {
            List<java.lang.reflect.Field> fieldList = Arrays.stream(objectClass.getDeclaredFields())
                    .filter(Objects::nonNull)
                    .filter(field -> field.getAnnotation(CompareField.class) != null)
                    .collect(Collectors.toList());

            for (java.lang.reflect.Field field : fieldList) {
                CompareField compareField = field.getAnnotation(CompareField.class);
                compareField(getObject(field, previousObject), getObject(field, newObject), field.getName(), compareField.displayName()).ifPresent(f -> diffList.add(f));
            }
        }
        return  diffList;
    }

    private Object getObject(java.lang.reflect.Field field, Object rootObject) {
        try {
            return new PropertyDescriptor(field.getName(), field.getDeclaringClass()).getReadMethod().invoke(rootObject);
        } catch (Exception e) {
            return null;
        }
    }
}
