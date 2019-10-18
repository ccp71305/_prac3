package com.inttra.mercury.ums.misc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.inttra.mercury.ums.model.attribute.AttributeIdValues;
import com.inttra.mercury.ums.model.attribute.AttributeSelection;
import com.inttra.mercury.ums.model.selections.Selection;
import com.inttra.mercury.ums.model.selections.Selections;

import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class RequestHelper {
    private static final ObjectMapper om = new ObjectMapper();
    public static Selections getSelectionsFromEncodedString(String encodeSelectionsString) {
        if (Strings.isNullOrEmpty(encodeSelectionsString)) {
            return null;
        }
        try {
            String jsonString = String.valueOf(Base64.getDecoder().decode(encodeSelectionsString.getBytes()));
            return om.readValue(jsonString, Selections.class);
        } catch (Exception ex) {
            throw new RuntimeException("Exception while reading enodedSelectedString", ex);
        }

    }

    public static List<String> parseSelectionsForAttributeId(Selections selections, AttributeIdValues attributeIdValues) {
        if(selections != null) {
            return selections.stream().filter(Objects::nonNull).map(Selection::getAttributes)
                    .filter(Objects::nonNull).flatMap(List::stream).filter(Objects::nonNull)
                    .filter(attributeSelection -> attributeIdValues.getIdValue().equalsIgnoreCase(attributeSelection.getAttributeId()))
                    .map(AttributeSelection::getOptions).filter(Objects::nonNull)
                    .flatMap(List::stream).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    public static String getSelectionValueForPrimaryCompany(Selections selections) {
        List<String> resultList = parseSelectionsForAttributeId(selections, AttributeIdValues.PrimaryCompany);
        return resultList.isEmpty() ? null : resultList.get(0);
    }

    public static List<String> getSelectionValuesForSecondayCompany(Selections selections) {
        return parseSelectionsForAttributeId(selections, AttributeIdValues.SecondaryCompany);
    }

    public static List<String> getSelectionValuesForRoles(Selections selections) {
        return parseSelectionsForAttributeId(selections, AttributeIdValues.Role);
    }
}
