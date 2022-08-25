package com.inttra.mercury.connections.model.connectionrules;

import com.inttra.mercury.connections.persistence.model.mercury.Field;

import java.util.Collection;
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
        if(value == null) {
            return NULL_STR;
        }

        if(value instanceof Collection) {
            return (String) ((Collection) value).stream()
                    .filter(Objects::nonNull)
                    .map(x -> String.valueOf(x))
                    .sorted()
                    .collect(Collectors.joining(", "));
        }

        return value.toString();
    }

}
