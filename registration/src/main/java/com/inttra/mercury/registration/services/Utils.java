package com.inttra.mercury.registration.services;

import com.inttra.mercury.registration.model.ProjectionType;
import com.inttra.mercury.registration.model.Projections;
import com.inttra.mercury.registration.model.RegistrationDetail;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class Utils {

    public static String getProjectionString(ProjectionType projectionType) {
        return getProjectionFieldList(projectionType).stream()
                .map(Field::getName)
                .collect(Collectors.joining(", "));
    }

    public static List<Field> getProjectionFieldList(ProjectionType projectionType) {
        return Arrays.stream(RegistrationDetail.class.getDeclaredFields())
                .filter(Objects::nonNull)
                .filter(field -> hasProjectionType(field, projectionType))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public static List<Field> getExclusionFieldList(ProjectionType projectionType) {
        return Arrays.stream(RegistrationDetail.class.getDeclaredFields())
                .filter(Objects::nonNull)
                .filter(field -> !hasProjectionType(field, projectionType))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private static boolean hasProjectionType(Field field, ProjectionType projectionType) {
        if(field != null && field.isAnnotationPresent(Projections.class)) {
            return Arrays.stream(field.getAnnotation(Projections.class).type())
                    .filter(Objects::nonNull).anyMatch(type -> projectionType.equals(type));
        }
        return false;
    }
}
