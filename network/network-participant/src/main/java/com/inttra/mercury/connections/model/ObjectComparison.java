package com.inttra.mercury.connections.model;

import com.inttra.mercury.connections.persistence.model.mercury.Field;
import com.inttra.mercury.util.JsonSupport;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public abstract class ObjectComparison<T> {

    private static final String NULL_STR = "EMPTY";

    protected abstract List<Field> getDifference(T objectToCompare);

    /**
     * This method compares and generates field if OLD and new value are different
     * @param oldValue
     * @param newValue
     * @param fieldName
     * @param displayName
     * @return
     */
    protected Optional<Field> compareField(Object oldValue, Object newValue, String fieldName, String displayName) {
        String oldValueStr = getStrValue(oldValue);
        String newValueStr = getStrValue(newValue);

        if(!oldValueStr.equals(newValueStr)) {
            return Optional.of(Field.builder()
                    .displayName(displayName)
                    .name(fieldName)
                    .oldValue(oldValueStr)
                    .newValue(newValueStr)
                    .build());
        }
        return Optional.empty();
    }

    private String getStrValue(Object value) {
        if (value == null) {
            return NULL_STR;
        }

        if (value instanceof Collection) {
            return (String) ((Collection) value).stream()
                    .filter(Objects::nonNull)
                    .map(x -> String.valueOf(x))
                    .sorted()
                    .collect(Collectors.joining(", "));
        }
        return value.toString();
    }

    protected <T extends FieldIdentifier> List<Field> compareDataFields(List<T> oldFields, List<T> newFields) {
        List<Field> diffFields = new ArrayList<>();
        if(oldFields != null) {
            List<FieldIdentifier> fieldListToCompare = newFields == null ? Collections.emptyList() : newFields.stream().map(item -> JsonSupport.deepCopy(item)).collect(Collectors.toList());

            /**
             * Compare every item in the first list with items in the second list.
             * When identifier is matched (match found) , remove the item from the second list.
             * After all iterations , any items left in the second list is considered to be newly added
             */
            for (FieldIdentifier field : oldFields) {
                Optional<FieldIdentifier> fieldToCompare = fieldListToCompare.stream().filter(field2 -> field.hasSameIdentifier(field2)).findFirst();
                String fieldStrToCompare = NULL_STR;
                if(fieldToCompare.isPresent()) {
                    fieldStrToCompare = fieldToCompare.get().toString();
                    fieldListToCompare.remove(fieldToCompare.get());
                }
                compareField(field.toString(), fieldStrToCompare, field.getFieldName(), field.getDisplayName()).ifPresent(f -> diffFields.add(f));
            }

            fieldListToCompare.forEach(newField -> {
                compareField(NULL_STR, newField.toString(), newField.getFieldName(), newField.getDisplayName()).ifPresent(f -> diffFields.add(f));
            });
        }
        return diffFields;
    }

}
